package com.example.apirest.tutorial;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

/**
 * Retrofit service interface for fetching posts from JSONPlaceholder.
 */
public interface PostService {
    String BASE_URL = "https://jsonplaceholder.typicode.com/";
    String API_ROUTE = "posts";

    @GET(API_ROUTE)
    Call<List<Post>> getPost();
}
