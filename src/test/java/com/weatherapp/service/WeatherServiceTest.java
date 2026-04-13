package com.weatherapp.service;

import com.weatherapp.exception.ApiException;
import com.weatherapp.model.WeatherData;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class WeatherServiceTest {

    @Test
    public void testGetCurrentWeatherSuccess() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        JsonObject mockResponse = new JsonObject();

        // Mock current_weather
        JsonObject current = new JsonObject();
        current.addProperty("time", "2023-10-01T12:00");
        current.addProperty("temperature", 20.0);
        current.addProperty("windspeed", 5.0);
        mockResponse.add("current_weather", current);

        // Mock hourly
        JsonObject hourly = new JsonObject();
        JsonArray times = new JsonArray();
        times.add("2023-10-01T12:00");
        hourly.add("time", times);

        JsonArray apparentTemp = new JsonArray();
        apparentTemp.add(18.0);
        hourly.add("apparent_temperature", apparentTemp);

        JsonArray humidity = new JsonArray();
        humidity.add(60.0);
        hourly.add("relativehumidity_2m", humidity);

        JsonArray precipitation = new JsonArray();
        precipitation.add(0.0);
        hourly.add("precipitation", precipitation);

        JsonArray cloudcover = new JsonArray();
        cloudcover.add(20.0);
        hourly.add("cloudcover", cloudcover);

        mockResponse.add("hourly", hourly);

        when(mockApiClient.getWeatherData(41.9028, 12.4964, "Europe/Rome")).thenReturn(mockResponse);

        WeatherService weatherService = new WeatherService(mockApiClient);
        WeatherData result = weatherService.getCurrentWeather(41.9028, 12.4964, "Europe/Rome");

        assertEquals(20.0, result.getTemperature(), 0.01);
        assertEquals(18.0, result.getFeelsLike(), 0.01);
        assertEquals(60, result.getHumidity());
        assertEquals(5.0, result.getWindSpeed(), 0.01);
        assertEquals(0.0, result.getPrecipitation(), 0.01);
        assertEquals(20, result.getCloudCover());
    }

    @Test(expected = ApiException.class)
    public void testGetCurrentWeatherApiException() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        when(mockApiClient.getWeatherData(anyDouble(), anyDouble(), anyString())).thenThrow(new ApiException("API error"));

        WeatherService weatherService = new WeatherService(mockApiClient);
        weatherService.getCurrentWeather(41.9028, 12.4964, "Europe/Rome");
    }
}