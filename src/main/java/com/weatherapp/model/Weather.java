package com.weatherapp.model;

import java.time.LocalDateTime;

/**
 * Aggregates location and weather information along with metadata.
 * 
 * This class combines LocationData and WeatherData to provide a complete
 * representation of weather information for a specific location, including
 * the timestamp of the last update.
 */
public class Weather {
    private LocationData location;
    private WeatherData currentWeather;
    private LocalDateTime lastUpdate;

    /**
     * Constructs a Weather object with location and weather data.
     * 
     * Automatically records the current timestamp as the last update time.
     * 
     * @param location the location data (city, country, coordinates, timezone)
     * @param currentWeather the current weather data (temperature, humidity, wind, etc.)
     */
    public Weather(LocationData location, WeatherData currentWeather) {
        this.location = location;
        this.currentWeather = currentWeather;
        this.lastUpdate = LocalDateTime.now();
    }

    public Weather(LocationData location2, WeatherData weatherData, LocalDateTime now) {
        //TODO Auto-generated constructor stub
    }

    /**
     * Retrieves the location data.
     * 
     * @return the LocationData object containing city, country, and coordinates
     */
    public LocationData getLocation() {
        return location;
    }

    /**
     * Retrieves the current weather data.
     * 
     * @return the WeatherData object containing temperature, humidity, wind speed, etc.
     */
    public WeatherData getCurrentWeather() {
        return currentWeather;
    }

    /**
     * Retrieves the timestamp of the last weather data update.
     * 
     * @return the LocalDateTime representing when this weather information was created
     */
    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    @Override
    public String toString() {
        return "=== Weather Information ===\n" +
                "Location: " + location + "\n" +
                "Time Zone: " + location.getTimezone() + "\n" +
                "Last Update: " + lastUpdate + "\n\n" +
                currentWeather.toString();
    }
}
