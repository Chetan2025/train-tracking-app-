package com.example.trainapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.text.HtmlCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trainapp.model.TrainReq;
import com.example.trainapp.model.TrainResp;
import com.example.trainapp.utils.APIService;
import com.example.trainapp.utils.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TrainViewActivity extends AppCompatActivity {

    public static final String EXTRA_TRAIN_NUMBER = "extra_train_number";

    private TextView tvTrainNumber;
    private TextView tvTrainStatus;
    private TextView tvCurrentStation;
    private TextView tvLoading;
    private RecyclerView rvStations;
    private APIService apiService;
    private StationAdapter stationAdapter;
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private Runnable refreshRunnable;
    private String trainNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_train_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        tvTrainNumber = findViewById(R.id.tvTrainNumber);
        tvTrainStatus = findViewById(R.id.tvTrainStatus);
        tvCurrentStation = findViewById(R.id.tvCurrentStation);
        tvLoading = findViewById(R.id.tvLoading);
        rvStations = findViewById(R.id.rvStations);

        rvStations.setLayoutManager(new LinearLayoutManager(this));
        stationAdapter = new StationAdapter();
        rvStations.setAdapter(stationAdapter);

        trainNumber = getIntent().getStringExtra(EXTRA_TRAIN_NUMBER);
        if (trainNumber == null || trainNumber.trim().isEmpty()) {
            trainNumber = "";
        }

        tvTrainNumber.setText("Train " + trainNumber);
        apiService = RetrofitClient.getClient().create(APIService.class);
        fetchLiveStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                fetchLiveStatus();
                refreshHandler.postDelayed(this, 30000);
            }
        };
        refreshHandler.postDelayed(refreshRunnable, 30000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }
    }

    private void fetchLiveStatus() {
        if (trainNumber.isEmpty()) {
            tvLoading.setText("Train number not available");
            return;
        }

        apiService.getTrainStatus(new TrainReq(trainNumber)).enqueue(new Callback<TrainResp>() {
            @Override
            public void onResponse(Call<TrainResp> call, Response<TrainResp> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    showError("Unable to fetch live status");
                    return;
                }

                TrainResp data = response.body();
                tvLoading.setVisibility(View.GONE);

                if (data.train_data != null) {
                    String status = data.train_data.train_status_message;
                    if (status == null || status.trim().isEmpty()) {
                        status = data.train_data.terminated ? "Train journey completed" : "Live status unavailable";
                    }
                    tvTrainStatus.setText(HtmlCompat.fromHtml(status, HtmlCompat.FROM_HTML_MODE_LEGACY));
                    tvTrainNumber.setText("Train " + value(data.train_data.train_no, trainNumber));

                    String current = value(data.train_data.current_station, "");
                    tvCurrentStation.setText(current.isEmpty()
                            ? (data.train_data.terminated ? "Journey completed" : "")
                            : "Current station: " + current);
                }

                List<TrainResp.Station> stations = data.stations == null
                        ? new ArrayList<>()
                        : data.stations;
                stationAdapter.submit(stations, data.train_data);
            }

            @Override
            public void onFailure(Call<TrainResp> call, Throwable t) {
                showError("Network error - please try again");
            }
        });
    }

    private void showError(String message) {
        tvLoading.setVisibility(View.VISIBLE);
        tvLoading.setText(message);
        tvTrainStatus.setText(message);
    }

    private String value(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private static class StationAdapter extends RecyclerView.Adapter<StationViewHolder> {
        private final List<TrainResp.Station> stations = new ArrayList<>();
        private TrainResp.TrainData trainData;

        void submit(List<TrainResp.Station> stationList, TrainResp.TrainData data) {
            stations.clear();
            stations.addAll(stationList);
            trainData = data;
            notifyDataSetChanged();
        }

        @Override
        public StationViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_train_station, parent, false);
            return new StationViewHolder(view);
        }

        @Override
        public void onBindViewHolder(StationViewHolder holder, int position) {
            TrainResp.Station station = stations.get(position);
            holder.bind(station, position, stations, trainData);
        }

        @Override
        public int getItemCount() {
            return stations.size();
        }
    }

    private static class StationViewHolder extends RecyclerView.ViewHolder {
        private final View dot;
        private final TextView name;
        private final TextView code;
        private final TextView actualTime;
        private final TextView scheduledTime;
        private final TextView platform;

        StationViewHolder(View itemView) {
            super(itemView);
            dot = itemView.findViewById(R.id.viewStationDot);
            name = itemView.findViewById(R.id.tvStationName);
            code = itemView.findViewById(R.id.tvStationCode);
            actualTime = itemView.findViewById(R.id.tvActualTime);
            scheduledTime = itemView.findViewById(R.id.tvScheduledTime);
            platform = itemView.findViewById(R.id.tvPlatform);
        }

        void bind(TrainResp.Station station, int position,
                  List<TrainResp.Station> stations, TrainResp.TrainData trainData) {
            name.setText(value(station.stationName, "Unknown station"));
            code.setText(value(station.stationCode, "") +
                    (station.distance == null ? "" : "  •  " + station.distance + " km"));

            String arrival = value(station.actual_arrival_time, "");
            String departure = value(station.actual_departure_time, "");
            if (!arrival.isEmpty() || !departure.isEmpty()) {
                StringBuilder actual = new StringBuilder("Actual: ");
                if (!arrival.isEmpty()) actual.append("Arr ").append(formatDateTime(station.actual_arrival_date, arrival));
                if (!departure.isEmpty()) {
                    if (actual.length() > 8) actual.append("  ");
                    actual.append("Dep ").append(formatDateTime(station.actual_departure_date, departure));
                }
                actualTime.setText(actual.toString());
                actualTime.setVisibility(View.VISIBLE);
            } else {
                actualTime.setText("Awaiting live update");
                actualTime.setVisibility(View.VISIBLE);
            }

            scheduledTime.setText("Scheduled: Arr " + value(station.arrivalTime, "--")
                    + "  •  Dep " + value(station.departureTime, "--"));
            platform.setText(value(station.expected_platform, "-").equals("-")
                    ? "Platform: --"
                    : "Platform: " + station.expected_platform);

            String state = getStationState(station, position, stations, trainData);
            if ("current".equals(state)) {
                dot.setBackgroundResource(R.drawable.station_dot_current);
            } else if ("passed".equals(state)) {
                dot.setBackgroundResource(R.drawable.station_dot_passed);
            } else {
                dot.setBackgroundResource(R.drawable.station_dot_upcoming);
            }
        }

        private String getStationState(TrainResp.Station station, int position,
                                       List<TrainResp.Station> stations,
                                       TrainResp.TrainData trainData) {
            if (trainData != null && trainData.terminated) {
                return "passed";
            }
            if (trainData != null && station.stationCode != null
                    && station.stationCode.equalsIgnoreCase(trainData.current_station)) {
                return "current";
            }

            int currentIndex = -1;
            if (trainData != null) {
                for (int i = 0; i < stations.size(); i++) {
                    TrainResp.Station item = stations.get(i);
                    if (item.stationCode != null
                            && item.stationCode.equalsIgnoreCase(trainData.current_station)) {
                        currentIndex = i;
                        break;
                    }
                }
            }
            if (currentIndex >= 0) {
                return position < currentIndex ? "passed" : "upcoming";
            }

            boolean hasActual = !value(station.actual_arrival_time, "").isEmpty()
                    || !value(station.actual_departure_time, "").isEmpty();
            return hasActual ? "passed" : "upcoming";
        }

        private String formatDateTime(String date, String time) {
            if (date == null || date.isEmpty()) return time;
            if (date.length() == 8) {
                return date.substring(6) + "/" + date.substring(4, 6) + "/" + date.substring(0, 4)
                        + " " + time;
            }
            return date + " " + time;
        }

        private String value(String value, String fallback) {
            return value == null || value.trim().isEmpty() ? fallback : value;
        }
    }
}