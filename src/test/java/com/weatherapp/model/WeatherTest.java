package com.weatherapp.model;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class WeatherTest {

    private LocationData locationData;
    private WeatherData weatherData;
    private Weather weather;

    @Before
    public void setUp() {
        locationData = new LocationData("Rome", "Italy", 41.9028, 12.4964, "Europe/Rome");
        weatherData = new WeatherData(20.0, 18.5, 70, 5.0, "Clear sky", 0.0, 25);
        weather = new Weather(locationData, weatherData);
    }

    @Test
    public void testWeatherConstructor_Valid() {
        assertNotNull(weather);
        assertNotNull(weather.getLocation());
        assertNotNull(weather.getCurrentWeather());
        assertNotNull(weather.getLastUpdate());
    }

    @Test
    public void testWeatherGetLocation() {
        LocationData location = weather.getLocation();
        assertEquals("Rome", location.getName());
        assertEquals("Italy", location.getCountry());
        assertEquals(41.9028, location.getLatitude(), 0.0001);
    }

    @Test
    public void testWeatherGetCurrentWeather() {
        WeatherData current = weather.getCurrentWeather();
        assertEquals(20.0, current.getTemperature(), 0.0001);
        assertEquals(70, current.getHumidity());
        assertEquals("Clear sky", current.getWeatherDescription());
    }

    @Test
    public void testWeatherGetLastUpdate_NotNull() {
        assertNotNull(weather.getLastUpdate());
    }

    @Test
    public void testWeatherGetLastUpdate_RecentTimestamp() {
        LocalDateTime lastUpdate = weather.getLastUpdate();
        LocalDateTime now = LocalDateTime.now();
        
        // Last update should be within the last second
        assertTrue(lastUpdate.isBefore(now) || lastUpdate.equals(now));
        assertTrue(lastUpdate.isAfter(now.minusSeconds(10)));
    }

    @Test
    public void testWeatherToString_ContainsLocation() {
        String result = weather.toString();
        assertTrue(result.contains("Rome"));
        assertTrue(result.contains("Italy"));
    }

    @Test
    public void testWeatherToString_ContainsWeatherData() {
        String result = weather.toString();
        assertTrue("condition", result.contains("Clear sky"));
        assertTrue("humidity", result.contains("70"));
    }

    @Test
    public void testWeatherToString_ContainsTimezone() {
        String result = weather.toString();
        assertTrue(result.contains("Europe/Rome"));
    }

    @Test
    public void testWeatherToString_ContainsLastUpdate() {
        String result = weather.toString();
        assertTrue(result.contains("Last Update"));
    }

    @Test
    public void testWeatherConstructor_LocationNull() {
        // Constructor should still work (not enforce null checks)
        Weather weather = new Weather(null, weatherData);
        assertNull(weather.getLocation());
        assertNotNull(weather.getCurrentWeather());
    }

    @Test
    public void testWeatherConstructor_WeatherDataNull() {
        // Constructor should still work
        Weather weather = new Weather(locationData, null);
        assertNotNull(weather.getLocation());
        assertNull(weather.getCurrentWeather());
    }

    @Test
    public void testWeatherLastUpdate_Precision() {
        LocalDateTime before = LocalDateTime.now();
        Weather weather1 = new Weather(locationData, weatherData);
        LocalDateTime after = LocalDateTime.now();
        
        LocalDateTime lastUpdate = weather1.getLastUpdate();
        assertTrue(lastUpdate.isAfter(before.minusSeconds(1)));
        assertTrue(lastUpdate.isBefore(after.plusSeconds(1)));
    }

    @Test
    public void testWeatherToString_FormatIsComplete() {
        String result = weather.toString();
        
        // Check all sections are present
        assertTrue(result.contains("=== Weather Information ==="));
        assertTrue(result.contains("Location:"));
        assertTrue(result.contains("Time Zone:"));
        assertTrue(result.contains("Last Update:"));
    }
}
