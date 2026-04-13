package com.weatherapp.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class LocationDataTest {
    
    @Test
    public void testLocationDataCreation() {
        LocationData location = new LocationData("Rome", "Italy", 41.9028, 12.4964, "Europe/Rome");
        
        assertEquals("Rome", location.getName());
        assertEquals("Italy", location.getCountry());
        assertEquals(41.9028, location.getLatitude(), 0.0001);
        assertEquals(12.4964, location.getLongitude(), 0.0001);
        assertEquals("Europe/Rome", location.getTimezone());
    }

    @Test
    public void testLocationDataToString() {
        LocationData location = new LocationData("Paris", "France", 48.8566, 2.3522, "Europe/Paris");
        String result = location.toString();
        
        assertTrue(result.contains("Paris"));
        assertTrue(result.contains("France"));
    }
}
