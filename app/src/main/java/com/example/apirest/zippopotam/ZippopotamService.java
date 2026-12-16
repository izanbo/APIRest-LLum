package com.example.apirest.zippopotam;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * Retrofit service interface for api.zippopotam.us Spanish postal code and Catalan locality search.
 */
public interface ZippopotamService {
    String BASE_URL = "https://api.zippopotam.us/";

    @GET("es/{cp}")
    Call<ZipResponse> getByPostalCode(@Path("cp") String postalCode);

    @GET("es/ct/{city}")
    Call<ZipResponse> getByCatalanCity(@Path("city") String cityName);
}
