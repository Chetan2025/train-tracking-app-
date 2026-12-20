package com.example.trainapp;

import android.os.Bundle;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.trainapp.model.TrainReq;
import com.example.trainapp.model.TrainResp;
import com.example.trainapp.utils.APIService;
import com.example.trainapp.utils.RetrofitClient;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String THEME_PREFERENCES = "app_theme";
    private static final String KEY_DARK_MODE = "dark_mode";

    TextInputEditText etTrainNumber, etTrainName;
    View btnSearch;
    View progressLoading;

    APIService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean darkMode = getSharedPreferences(THEME_PREFERENCES, MODE_PRIVATE)
                .getBoolean(KEY_DARK_MODE, false);
        AppCompatDelegate.setDefaultNightMode(darkMode
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        etTrainNumber = findViewById(R.id.etTrainNumber);
        etTrainName = findViewById(R.id.etTrainName);
        btnSearch = findViewById(R.id.btnSearch);
        progressLoading = findViewById(R.id.progressLoading);
        View cardLiveStatus = findViewById(R.id.cardLiveStatus);
        View themeToggle = findViewById(R.id.btnThemeToggle);
        View profileButton = findViewById(R.id.btnProfile);
        TextView themeToggleIcon = findViewById(R.id.tvThemeToggleIcon);
        updateThemeIcon(themeToggleIcon, darkMode);

        apiService = RetrofitClient.getClient().create(APIService.class);

        profileButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfileActivity.class)));

        themeToggle.setOnClickListener(v -> {
            boolean enableDarkMode = !getSharedPreferences(THEME_PREFERENCES, MODE_PRIVATE)
                    .getBoolean(KEY_DARK_MODE, false);
            getSharedPreferences(THEME_PREFERENCES, MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_DARK_MODE, enableDarkMode)
                    .apply();
            AppCompatDelegate.setDefaultNightMode(enableDarkMode
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        });

        cardLiveStatus.setOnClickListener(v -> {
            String trainNo = etTrainNumber.getText().toString().trim();
            if (trainNo.isEmpty()) {
                Toast.makeText(
                        MainActivity.this,
                        "Please enter Train Number",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Intent intent = new Intent(MainActivity.this, TrainViewActivity.class);
            intent.putExtra(TrainViewActivity.EXTRA_TRAIN_NUMBER, trainNo);
            startActivity(intent);
        });

        btnSearch.setOnClickListener(v -> {

            String trainNo = etTrainNumber.getText().toString().trim();
            String trainName = etTrainName.getText().toString().trim();

            // Train Number ko priority
            if (!trainNo.isEmpty()) {

                getTrainStatus(trainNo);

            } else if (!trainName.isEmpty()) {

                Toast.makeText(
                        MainActivity.this,
                        "Train name search is not supported yet. Please enter train number.",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        MainActivity.this,
                        "Please enter Train Number or Train Name",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void updateThemeIcon(TextView icon, boolean darkMode) {
        icon.setText(darkMode ? "☀️" : "🌙");
        icon.setContentDescription(darkMode ? "Switch to light theme" : "Switch to dark theme");
    }

    private void getTrainStatus(String trainNo) {

        TrainReq request = new TrainReq(trainNo);
        progressLoading.setVisibility(View.VISIBLE);

        apiService.getTrainStatus(request).enqueue(new Callback<TrainResp>() {

            @Override
            public void onResponse(
                    Call<TrainResp> call,
                    Response<TrainResp> response
            ) {
                progressLoading.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {

                    TrainResp data = response.body();

                    Log.d("TRAIN_API", "API Success");

                    if (data.train_data != null) {

                        Log.d("TRAIN_API",
                                "Train Number: " + data.train_data.train_no);

                        Log.d("TRAIN_API",
                                "Current Station: " + data.train_data.current_station);

                        Log.d("TRAIN_API",
                                "Status: " + data.train_data.train_status_message);
                    }

                    if (data.stations != null) {

                        Log.d("TRAIN_API",
                                "Total Stations: " + data.stations.size());

                        for (TrainResp.Station station : data.stations) {

                            Log.d("TRAIN_API",
                                    station.stationName + " - " +
                                            station.stationCode);
                        }
                    }

                    Toast.makeText(
                            MainActivity.this,
                            "API Success",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent = new Intent(MainActivity.this, TrainViewActivity.class);
                    intent.putExtra(TrainViewActivity.EXTRA_TRAIN_NUMBER, trainNo);
                    startActivity(intent);

                } else {

                    Log.e("TRAIN_API",
                            "Error Code: " + response.code());

                    Toast.makeText(
                            MainActivity.this,
                            "API Failed",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<TrainResp> call, Throwable t) {
                progressLoading.setVisibility(View.GONE);

                Log.e("TRAIN_API", "API Failed: " + t.getMessage());

                Toast.makeText(
                        MainActivity.this,
                        "API Failed",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}