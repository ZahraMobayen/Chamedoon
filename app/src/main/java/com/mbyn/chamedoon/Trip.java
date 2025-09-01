
package com.mbyn.chamedoon;

import java.util.List;

public class Trip {
    private String tripId;
    private String name;
    private String destination;
    private long startDate;
    private long endDate;
    private String userId;
    private String imageUrl;
    private List<String> travelers;
    private long alarmDate;
    private double destinationLatitude;
    private double destinationLongitude;
    private String category;


    public Trip() {}

    public Trip(String tripId, String name, String destination, long startDate, long endDate, String userId) {
        this.tripId = tripId;
        this.name = name;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.userId = userId;
        this.imageUrl = "";
        this.travelers = null;
        this.alarmDate = 0;
        this.destinationLatitude = 0.0;
        this.destinationLongitude = 0.0;
        this.category = "تفریحی";
    }



    public String getTripId() { return tripId; }
    public void setTripId(String tripId) { this.tripId = tripId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public long getStartDate() { return startDate; }
    public void setStartDate(long startDate) { this.startDate = startDate; }

    public long getEndDate() { return endDate; }
    public void setEndDate(long endDate) { this.endDate = endDate; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }


    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }


    public List<String> getTravelers() { return travelers; }
    public void setTravelers(List<String> travelers) { this.travelers = travelers; }

    public long getAlarmDate() { return alarmDate; }
    public void setAlarmDate(long alarmDate) { this.alarmDate = alarmDate; }

    public double getDestinationLatitude() { return destinationLatitude; }
    public void setDestinationLatitude(double destinationLatitude) { this.destinationLatitude = destinationLatitude; }

    public double getDestinationLongitude() { return destinationLongitude; }
    public void setDestinationLongitude(double destinationLongitude) { this.destinationLongitude = destinationLongitude; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}