package com.example.apirest.common;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Factory helper for creating Retrofit instances with Gson serialization.
 */
public final class RetrofitClient {

    private RetrofitClient() {
    }

    /**
     * Creates a Retrofit service implementation for the given base URL and interface.
     */
    public static <T> T createService(String baseUrl, Class<T> serviceClass) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        return retrofit.create(serviceClass);
    }
}
