package com.example.trainapp.utils;

import com.example.trainapp.model.TrainReq;
import com.example.trainapp.model.TrainResp;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface APIService {

    @POST("train/")
    Call<TrainResp> getTrainStatus(@Body TrainReq request);

}