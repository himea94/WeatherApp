package com.weatherapp.service;

import com.weatherapp.exception.ApiException;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.exception.RateLimitException;
import com.weatherapp.model.LocationData;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for searching and retrieving location data from the Open-Meteo Geocoding API.
 * 
 * This class handles city name searches, returning geographical coordinates,
 * country information, and timezone data for a given location.
 */
public class LocationService {
    private static final Logger logger = LoggerFactory.getLogger(LocationService.class);
    private final ApiClient apiClient;

    /**
     * Constructs a LocationService with the specified API client.
     * 
     * @param apiClient the API client used for making location data requests
     */
    public LocationService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Searches for a location by city name.
     * 
     * Queries the Open-Meteo Geocoding API for a city name and returns the first
     * matching location with its coordinates, country, and timezone information.
     * The search is case-insensitive and whitespace-tolerant.
     * 
     * Example:
     * <pre>
     * LocationData rome = locationService.searchLocation("Rome");
     * // Returns: LocationData(name="Rome", country="Italy", 
     * //          latitude=41.9028, longitude=12.4964, timezone="Europe/Rome")
     * </pre>
     * 
     * @param cityName the name of the city to search for (cannot be null or empty)
     * @return a LocationData object containing city, country, and geographical information
     * @throws CityNotFoundException if the city is not found or cityName is empty/null
     * @throws RateLimitException if the API rate limit has been exceeded
     * @throws ApiException if an error occurs while communicating with the API
     */
    public LocationData searchLocation(String cityName) throws CityNotFoundException, RateLimitException, ApiException {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new CityNotFoundException("City name cannot be empty");
        }
        try {
            JsonObject response = apiClient.getLocationData(cityName);

            if (!response.has("results") || response.getAsJsonArray("results").size() == 0) {
                logger.warn("Location not found: " + cityName);
                throw new CityNotFoundException("No results found for: " + cityName);
            }

            JsonArray results = response.getAsJsonArray("results");
            JsonObject location = results.get(0).getAsJsonObject();

            String name = location.get("name").getAsString();
            String country = location.has("country") ? location.get("country").getAsString() : "Unknown";
            double latitude = location.get("latitude").getAsDouble();
            double longitude = location.get("longitude").getAsDouble();
            String timezone = location.has("timezone") ? location.get("timezone").getAsString() : "UTC";

            logger.info("Location found: " + name + ", " + country);
            return new LocationData(name, country, latitude, longitude, timezone);
        } catch (CityNotFoundException e) {
            throw e;
        } catch (RateLimitException e) {
            throw e;
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error searching location: " + e.getMessage());
            throw new ApiException("Failed to search location: " + e.getMessage(), e);
        }
    }
}
