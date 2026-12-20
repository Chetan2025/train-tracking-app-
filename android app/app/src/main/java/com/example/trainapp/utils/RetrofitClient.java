package com.example.trainapp.utils;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static Retrofit retrofit;

    public static Retrofit getClient() {

        if (retrofit == null) {

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://train-tracking-app-xahz.onrender.com/") // live backend
//                    .baseUrl("http://10.0.2.2:8000/") // only for laptop
//                    .baseUrl("http://10.227.158.201:8000/") // for mobile ipv4 ip hai network ki
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

        }

        return retrofit;
    }
}