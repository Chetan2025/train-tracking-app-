package com.example.trainapp;

import com.example.trainapp.model.TrainResp;
import com.google.gson.Gson;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void parsesProviderStationStringValues() {
        String response = "{\"train_data\":{\"train_no\":\"12345\","
                + "\"current_station\":\"HWH\",\"terminated\":false,"
                + "\"train_status_message\":\"Train has not started\"},"
                + "\"stations\":[{\"stationCode\":\"HWH\","
                + "\"haltTime\":\"--\",\"expected_platform\":\"-\"},"
                + "{\"stationCode\":\"BWN\",\"haltTime\":\"02:00\","
                + "\"expected_platform\":\"1\"}]}";

        TrainResp trainResp = new Gson().fromJson(response, TrainResp.class);

        assertEquals("--", trainResp.stations.get(0).haltTime);
        assertEquals("-", trainResp.stations.get(0).expected_platform);
        assertEquals("02:00", trainResp.stations.get(1).haltTime);
        assertEquals("1", trainResp.stations.get(1).expected_platform);
    }
}