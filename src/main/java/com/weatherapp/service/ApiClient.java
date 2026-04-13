package com.weatherapp.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.weatherapp.exception.ApiException;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.exception.RateLimitException;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class ApiClient {
    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);
    private static final String GEOCODING_API = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String WEATHER_API = "https://api.open-meteo.com/v1/forecast";

    private final OkHttpClient client;

    public ApiClient() {
        this.client = new OkHttpClient();
    }

    public JsonObject getLocationData(String cityName) throws CityNotFoundException, RateLimitException, ApiException {
        String encodedCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
        String url = GEOCODING_API + "?name=" + encodedCity + "&count=1&language=en&format=json";
        logger.info("Fetching location data for: " + cityName);

        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                switch (response.code()) {
                    case 404:
                        throw new CityNotFoundException("City not found: " + cityName);
                    case 429:
                        int retryAfter = parseRetryAfter(response);
                        throw new RateLimitException("Rate limit exceeded", retryAfter);
                    default:
                        throw new ApiException("API error: " + response.code() + " - " + response.message());
                }
            }

            String responseBody = response.body().string();
            logger.debug("Location API response: " + responseBody);
            return JsonParser.parseString(responseBody).getAsJsonObject();
        } catch (IOException e) {
            throw new ApiException("Network error", e);
        }
    }

    public JsonObject getWeatherData(double latitude, double longitude, String timezone) throws RateLimitException, ApiException {
        String encodedTimezone = URLEncoder.encode(timezone, StandardCharsets.UTF_8);
        String url = String.format(java.util.Locale.US, WEATHER_API + "?latitude=%.4f&longitude=%.4f&current_weather=true&hourly=relativehumidity_2m,apparent_temperature,precipitation,cloudcover,windspeed_10m&timezone=%s",
                latitude, longitude, encodedTimezone);
        logger.info("Fetching weather data for coordinates: " + latitude + ", " + longitude);
        logger.debug("Weather API URL: " + url);

        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                switch (response.code()) {
                    case 429:
                        int retryAfter = parseRetryAfter(response);
                        throw new RateLimitException("Rate limit exceeded", retryAfter);
                    default:
                        throw new ApiException("API error: " + response.code() + " - " + response.message());
                }
            }

            String responseBody = response.body().string();
            logger.debug("Weather API response: " + responseBody);
            return JsonParser.parseString(responseBody).getAsJsonObject();
        } catch (IOException e) {
            throw new ApiException("Network error", e);
        }
    }

    private int parseRetryAfter(Response response) {
        String retryAfterHeader = response.header("Retry-After");
        if (retryAfterHeader != null) {
            try {
                return Integer.parseInt(retryAfterHeader);
            } catch (NumberFormatException e) {
                logger.warn("Invalid Retry-After header: " + retryAfterHeader);
            }
        }
        return 60; // default to 60 seconds
    }
}
