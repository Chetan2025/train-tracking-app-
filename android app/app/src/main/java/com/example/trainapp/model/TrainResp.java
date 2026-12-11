package com.example.trainapp.model;

import java.util.ArrayList;

public class TrainResp {

    public TrainData train_data;
    public ArrayList<Station> stations;

    public static class TrainData {

        public String train_no;
        public String current_station;
        public boolean terminated;
        public String train_status_message;
    }

    public static class Station {

        public String stationCode;
        public String stationName;
        public String arrivalTime;
        public String departureTime;
        public String routeNumber;
        public Integer haltTime;
        public String distance;
        public String dayCount;
        public String stnSerialNumber;
        public String boardingDisabled;
        public String status;
        public String actual_arrival_date;
        public String actual_departure_date;
        public String actual_arrival_time;
        public String actual_departure_time;
        public Integer expected_platform;
    }
}