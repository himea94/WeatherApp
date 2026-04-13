package com.weatherapp.service;

import com.weatherapp.exception.ApiException;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.exception.RateLimitException;
import com.weatherapp.model.LocationData;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocationServiceTest {

    @Test
    public void testSearchLocationSuccess() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        JsonObject mockResponse = new JsonObject();
        JsonArray results = new JsonArray();
        JsonObject location = new JsonObject();
        location.addProperty("name", "Rome");
        location.addProperty("country", "Italy");
        location.addProperty("latitude", 41.9028);
        location.addProperty("longitude", 12.4964);
        location.addProperty("timezone", "Europe/Rome");
        results.add(location);
        mockResponse.add("results", results);

        when(mockApiClient.getLocationData("Rome")).thenReturn(mockResponse);

        LocationService locationService = new LocationService(mockApiClient);
        LocationData result = locationService.searchLocation("Rome");

        assertEquals("Rome", result.getName());
        assertEquals("Italy", result.getCountry());
        assertEquals(41.9028, result.getLatitude(), 0.0001);
        assertEquals(12.4964, result.getLongitude(), 0.0001);
        assertEquals("Europe/Rome", result.getTimezone());
    }

    @Test(expected = CityNotFoundException.class)
    public void testSearchLocationNotFound() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        JsonObject mockResponse = new JsonObject();
        mockResponse.add("results", new JsonArray()); // Empty results

        when(mockApiClient.getLocationData("UnknownCity")).thenReturn(mockResponse);

        LocationService locationService = new LocationService(mockApiClient);
        locationService.searchLocation("UnknownCity");
    }

    @Test(expected = CityNotFoundException.class)
    public void testSearchLocationEmptyCity() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        LocationService locationService = new LocationService(mockApiClient);
        locationService.searchLocation("");
    }

    @Test(expected = CityNotFoundException.class)
    public void testSearchLocationNullCity() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        LocationService locationService = new LocationService(mockApiClient);
        locationService.searchLocation(null);
    }

    @Test
    public void testSearchLocationDefaultsWhenCountryAndTimezoneMissing() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        JsonObject mockResponse = new JsonObject();
        JsonArray results = new JsonArray();
        JsonObject location = new JsonObject();
        location.addProperty("name", "Nowhere");
        // no country
        location.addProperty("latitude", 0.0);
        location.addProperty("longitude", 0.0);
        // no timezone
        results.add(location);
        mockResponse.add("results", results);

        when(mockApiClient.getLocationData("Nowhere")).thenReturn(mockResponse);

        LocationService locationService = new LocationService(mockApiClient);
        LocationData result = locationService.searchLocation("Nowhere");

        assertEquals("Nowhere", result.getName());
        assertEquals("Unknown", result.getCountry()); // default
        assertEquals(0.0, result.getLatitude(), 0.0001);
        assertEquals(0.0, result.getLongitude(), 0.0001);
        assertEquals("UTC", result.getTimezone()); // default
    }

    @Test(expected = RateLimitException.class)
    public void testSearchLocationPropagatesRateLimitException() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        // RateLimitException requires (String message, int retryAfter)
        when(mockApiClient.getLocationData("AnyCity")).thenThrow(new RateLimitException("Rate limit exceeded", 60));

        LocationService locationService = new LocationService(mockApiClient);
        locationService.searchLocation("AnyCity");
    }

    @Test(expected = ApiException.class)
    public void testSearchLocationPropagatesApiException() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        when(mockApiClient.getLocationData("AnyCity")).thenThrow(new ApiException("API error"));

        LocationService locationService = new LocationService(mockApiClient);
        locationService.searchLocation("AnyCity");
    }

    @Test(expected = ApiException.class)
    public void testSearchLocationWrapsUnexpectedExceptionsInApiException() throws Exception {
        ApiClient mockApiClient = mock(ApiClient.class);
        when(mockApiClient.getLocationData("AnyCity")).thenThrow(new RuntimeException("unexpected"));

        LocationService locationService = new LocationService(mockApiClient);
        locationService.searchLocation("AnyCity");
    }
}