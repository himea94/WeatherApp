package com.weatherapp.model;

public class LocationData {
    private String name;
    private String country;
    private double latitude;
    private double longitude;
    private String timezone;

    public LocationData(String name, String country, double latitude, double longitude, String timezone) {
        this.name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timezone = timezone;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getTimezone() {
        return timezone;
    }

    @Override
    public String toString() {
        return name + ", " + country + " (" + latitude + ", " + longitude + ")";
    }
}
