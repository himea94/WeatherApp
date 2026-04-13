package com.weatherapp.service;

import com.weatherapp.exception.ApiException;
import com.weatherapp.exception.RateLimitException;
import com.weatherapp.model.WeatherData;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for retrieving and processing weather data from the Open-Meteo API.
 * 
 * This class handles communication with the weather API, parsing responses,
 * and converting raw data into WeatherData objects with human-readable descriptions.
 */
public class WeatherService {
    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);
    private final ApiClient apiClient;

    private static final Map<Integer, String> WMO_CODES = new HashMap<>();

    static {
        WMO_CODES.put(0, "Clear sky");
        WMO_CODES.put(1, "Mainly clear");
        WMO_CODES.put(2, "Partly cloudy");
        WMO_CODES.put(3, "Overcast");
        WMO_CODES.put(45, "Foggy");
        WMO_CODES.put(48, "Depositing rime fog");
        WMO_CODES.put(51, "Light drizzle");
        WMO_CODES.put(53, "Moderate drizzle");
        WMO_CODES.put(55, "Dense drizzle");
        WMO_CODES.put(61, "Slight rain");
        WMO_CODES.put(63, "Moderate rain");
        WMO_CODES.put(65, "Heavy rain");
        WMO_CODES.put(71, "Slight snow");
        WMO_CODES.put(73, "Moderate snow");
        WMO_CODES.put(75, "Heavy snow");
        WMO_CODES.put(80, "Slight rain showers");
        WMO_CODES.put(81, "Moderate rain showers");
        WMO_CODES.put(82, "Violent rain showers");
        WMO_CODES.put(85, "Slight snow showers");
        WMO_CODES.put(86, "Heavy snow showers");
        WMO_CODES.put(95, "Thunderstorm");
        WMO_CODES.put(96, "Thunderstorm with slight hail");
        WMO_CODES.put(99, "Thunderstorm with heavy hail");
    }

    /**
     * Constructs a WeatherService with the specified API client.
     * 
     * @param apiClient the API client used for making weather data requests
     */
    public WeatherService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Retrieves the API client used by this service.
     * 
     * @return the ApiClient instance
     */
    public ApiClient getApiClient() {
        return apiClient;
    }

    /**
     * Retrieves current weather data for the specified location.
     * 
     * Fetches weather information from the Open-Meteo API for the given coordinates
     * and timezone. The method processes the response to extract temperature, humidity,
     * wind speed, precipitation, and cloud cover information, generating a human-readable
     * weather description based on these metrics.
     * 
     * @param latitude the latitude coordinate of the location
     * @param longitude the longitude coordinate of the location
     * @param timezone the timezone identifier (e.g., "Europe/Rome")
     * @return a WeatherData object containing current weather information
     * @throws RateLimitException if the API rate limit has been exceeded
     * @throws ApiException if an error occurs while fetching or processing weather data
     */
    public WeatherData getCurrentWeather(double latitude, double longitude, String timezone) throws RateLimitException, ApiException {
        try {
            JsonObject response = apiClient.getWeatherData(latitude, longitude, timezone);
            JsonObject current = response.getAsJsonObject("current_weather");
            JsonObject hourly = response.getAsJsonObject("hourly");

            String currentTime = current.get("time").getAsString();
            int index = findHourlyIndex(hourly.getAsJsonArray("time"), currentTime);
            if (index < 0) {
                index = hourly.getAsJsonArray("time").size() - 1;
            }

            double temperature = current.get("temperature").getAsDouble();
            double feelsLike = getHourlyValue(hourly, "apparent_temperature", index);
            int humidity = (int) getHourlyValue(hourly, "relativehumidity_2m", index);
            double windSpeed = current.get("windspeed").getAsDouble();
            double precipitation = getHourlyValue(hourly, "precipitation", index);
            int cloudCover = (int) getHourlyValue(hourly, "cloudcover", index);

            String description = inferWeatherDescription(cloudCover, precipitation, humidity);

            logger.info("Weather data retrieved successfully");
            return new WeatherData(temperature, feelsLike, humidity, windSpeed, description, precipitation, cloudCover);
        } catch (Exception e) {
            logger.error("Error fetching weather: " + e.getMessage());
            if (e instanceof RateLimitException) {
                throw (RateLimitException) e;
            } else if (e instanceof ApiException) {
                throw (ApiException) e;
            } else {
                throw new ApiException("Failed to fetch weather data: " + e.getMessage(), e);
            }
        }
    }

    private int findHourlyIndex(JsonArray times, String targetTime) {
        for (int i = 0; i < times.size(); i++) {
            if (times.get(i).getAsString().equals(targetTime)) {
                return i;
            }
        }
        return -1;
    }

    private double getHourlyValue(JsonObject hourly, String fieldName, int index) {
        JsonArray values = hourly.getAsJsonArray(fieldName);
        return values.get(index).getAsDouble();
    }

    private String inferWeatherDescription(int cloudCover, double precipitation, int humidity) {
        if (precipitation > 0.5) {
            return precipitation > 5 ? "Heavy rain" : "Light rain";
        } else if (cloudCover > 80) {
            return "Overcast";
        } else if (cloudCover > 50) {
            return "Partly cloudy";
        } else if (cloudCover > 20) {
            return "Mostly clear";
        }
        return "Clear sky";
    }
}
