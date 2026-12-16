package com.example.apirest.electricity;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit service interface for the Spanish REE / ESIOS public PVPC electricity price API.
 */
public interface EsiosService {
    String BASE_URL = "https://api.esios.ree.es/";

    @GET("archives/70/download_json")
    Call<EsiosResponse> getPvpcPrices(
            @Query("locale") String locale,
            @Query("date") String date
    );
}
