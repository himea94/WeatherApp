package com.weatherapp.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class WeatherDataTest {
    
    @Test
    public void testWeatherDataCreation() {
        WeatherData weather = new WeatherData(25.5, 24.0, 65, 15.0, "Partly cloudy", 0.0, 40);
        
        assertEquals(25.5, weather.getTemperature(), 0.0001);
        assertEquals(24.0, weather.getFeelsLike(), 0.0001);
        assertEquals(65, weather.getHumidity());
        assertEquals(15.0, weather.getWindSpeed(), 0.0001);
        assertEquals("Partly cloudy", weather.getWeatherDescription());
    }

    @Test
    public void testWeatherDataToString() {
        WeatherData weather = new WeatherData(20.0, 19.0, 70, 10.0, "Clear", 0.0, 20);
        String result = weather.toString();
        
        assertTrue(result.contains("Clear"));
        assertTrue(result.contains("Humidity: 70") || result.contains("70%"));
    }
}
