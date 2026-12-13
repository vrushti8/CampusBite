package com.example.campusbite.network;

import com.example.campusbite.BuildConfig;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private static final CampusBiteApi API = new Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL.endsWith("/") ? BuildConfig.API_BASE_URL : BuildConfig.API_BASE_URL + "/")
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(CampusBiteApi.class);
    private ApiClient() { }
    public static CampusBiteApi api() { return API; }
}
