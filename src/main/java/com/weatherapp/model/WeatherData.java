package com.weatherapp.model;

public class WeatherData {
    private double temperature;
    private double feelsLike;
    private int humidity;
    private double windSpeed;
    private String weatherDescription;
    private double precipitation;
    private int cloudCover;

    public WeatherData(double temperature, double feelsLike, int humidity, double windSpeed,
                       String weatherDescription, double precipitation, int cloudCover) {
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.weatherDescription = weatherDescription;
        this.precipitation = precipitation;
        this.cloudCover = cloudCover;
    }

    public double getTemperature() {
        return temperature;
    }

    public double getFeelsLike() {
        return feelsLike;
    }

    public int getHumidity() {
        return humidity;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public String getWeatherDescription() {
        return weatherDescription;
    }

    public double getPrecipitation() {
        return precipitation;
    }

    public int getCloudCover() {
        return cloudCover;
    }

    @Override
    public String toString() {
        return String.format("Temperature: %.1f°C (feels like %.1f°C)\n" +
                        "Weather: %s\n" +
                        "Humidity: %d%%\n" +
                        "Wind Speed: %.1f km/h\n" +
                        "Precipitation: %.1f mm\n" +
                        "Cloud Cover: %d%%",
                temperature, feelsLike, weatherDescription, humidity, windSpeed, precipitation, cloudCover);
    }
}
