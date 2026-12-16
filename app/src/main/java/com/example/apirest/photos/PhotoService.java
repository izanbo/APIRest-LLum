package com.example.apirest.photos;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

/**
 * Retrofit service interface for fetching photos from JSONPlaceholder.
 */
public interface PhotoService {
    String BASE_URL = "https://jsonplaceholder.typicode.com/";

    @GET("photos")
    Call<List<Photo>> getPhotos();
}
