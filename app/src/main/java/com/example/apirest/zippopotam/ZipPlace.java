package com.example.apirest.zippopotam;

import com.google.gson.annotations.SerializedName;

/**
 * Represents a single place entry returned by api.zippopotam.us.
 */
public class ZipPlace {

    @SerializedName("place name")
    private String placeName;

    @SerializedName("longitude")
    private String longitude;

    @SerializedName("latitude")
    private String latitude;

    @SerializedName("state")
    private String state;

    @SerializedName("post code")
    private String postCode;

    public String getPlaceName() {
        return placeName;
    }

    public String getLongitude() {
        return longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public String getState() {
        return state;
    }

    public String getPostCode() {
        return postCode;
    }
}
