
package com.mbyn.chamedoon;

import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.Exclude;

public class SavedLocation {


    private String locationId;
    private String userId;
    private String name;
    private double latitude;
    private double longitude;


    public SavedLocation() {

    }


    public SavedLocation(String locationId, String userId, String name, double latitude, double longitude) {
        this.locationId = locationId;
        this.userId = userId;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }



    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }



    @Exclude
    public LatLng getLatLng() {
        return new LatLng(this.latitude, this.longitude);
    }
}