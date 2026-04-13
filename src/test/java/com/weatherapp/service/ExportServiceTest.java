package com.weatherapp.service;

import com.weatherapp.model.LocationData;
import com.weatherapp.model.Weather;
import com.weatherapp.model.WeatherData;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ExportServiceTest {

    private static final String EXPORTS_DIR = "exports";
    private static final String CSV_HEADER = "City,Country,Latitude,Longitude,Timezone,Temperature(°C),FeelsLike(°C),Humidity(%),WindSpeed(km/h),Condition,Precipitation(mm),CloudCover(%),Timestamp";

    @Before
    public void setUp() throws Exception {
        deleteExportsDirectory();
    }

    @After
    public void tearDown() throws Exception {
        deleteExportsDirectory();
    }

    private void deleteExportsDirectory() {
        File dir = new File(EXPORTS_DIR);
        if (dir.exists()) {
            deleteRecursively(dir);
        }
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) {
                    deleteRecursively(c);
                }
            }
        }
        // ignore return value
        f.delete();
    }

    /**
     * Builds a Weather instance using the real constructors present in your model classes:
     * - LocationData(String name, String country, double latitude, double longitude, String timezone)
     * - WeatherData(double temperature, double feelsLike, int humidity, double windSpeed, String weatherDescription, double precipitation, int cloudCover)
     * - Weather(LocationData location, WeatherData currentWeather)
     */
    private Weather buildSampleWeather(String cityName) {
        LocationData location = new LocationData(
                cityName,
                "TestCountry",
                10.1234,
                20.5678,
                "Test/Zone"
        );

        WeatherData weatherData = new WeatherData(
                15.5,   // temperature
                14.0,   // feelsLike
                80,     // humidity
                12.3,   // windSpeed
                "Sunny",// weatherDescription
                0.0,    // precipitation
                10      // cloudCover
        );

        // Use the 2-arg constructor that initializes lastUpdate internally
        return new Weather(location, weatherData);
    }

    @Test
    public void testExportToCSVCreatesFileAndContainsCorrectContent() throws Exception {
        ExportService exportService = new ExportService();

        Weather weather = buildSampleWeather("Rome");
        String path = exportService.exportToCSV(weather);

        assertNotNull(path);
        File file = new File(path);
        assertTrue("CSV file should exist", file.exists());
        assertTrue("CSV file should be inside exports directory", file.getPath().startsWith(EXPORTS_DIR + File.separator));

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String header = reader.readLine();
            assertEquals(CSV_HEADER, header);

            String dataLine = reader.readLine();
            assertNotNull("There should be a data line", dataLine);
            assertTrue("Data line should start with city and country", dataLine.startsWith("Rome,TestCountry,"));
        }
    }

    @Test
    public void testExportMultipleToCSVCreatesFileWithMultipleRows() throws Exception {
        ExportService exportService = new ExportService();

        Weather w1 = buildSampleWeather("Rome");
        Weather w2 = buildSampleWeather("Paris");
        Weather w3 = buildSampleWeather("London");

        List<Weather> list = Arrays.asList(w1, w2, w3);
        String path = exportService.exportMultipleToCSV(list);

        assertNotNull(path);
        File file = new File(path);
        assertTrue(file.exists());
        assertTrue(file.getPath().startsWith(EXPORTS_DIR + File.separator));

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String header = reader.readLine();
            assertEquals(CSV_HEADER, header);

            String line1 = reader.readLine();
            String line2 = reader.readLine();
            String line3 = reader.readLine();

            assertNotNull(line1);
            assertNotNull(line2);
            assertNotNull(line3);

            assertTrue(line1.startsWith("Rome,TestCountry,"));
            assertTrue(line2.startsWith("Paris,TestCountry,"));
            assertTrue(line3.startsWith("London,TestCountry,"));
        }
    }

    @Test(expected = IOException.class)
    public void testExportMultipleToCSVThrowsOnEmptyList() throws Exception {
        ExportService exportService = new ExportService();
        exportService.exportMultipleToCSV(Arrays.asList());
    }

}