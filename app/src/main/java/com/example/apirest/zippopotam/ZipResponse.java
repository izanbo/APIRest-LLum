package com.example.apirest.zippopotam;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Root response returned by api.zippopotam.us for postal code and locality queries.
 */
public class ZipResponse {

    @SerializedName("country")
    private String country;

    @SerializedName("post code")
    private String postCode;

    @SerializedName("state")
    private String state;

    @SerializedName("places")
    private List<ZipPlace> places;

    public String getCountry() {
        return country;
    }

    public String getPostCode() {
        return postCode;
    }

    public String getState() {
        return state;
    }

    public List<ZipPlace> getPlaces() {
        return places;
    }
}
