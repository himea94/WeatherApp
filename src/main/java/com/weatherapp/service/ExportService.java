package com.weatherapp.service;

import com.weatherapp.model.Weather;
import com.weatherapp.model.LocationData;
import com.weatherapp.model.WeatherData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Service for exporting weather data to CSV format.
 * 
 * This class handles the creation and storage of weather data exports,
 * creating the exports directory if needed and writing data in CSV format.
 */
public class ExportService {
    private static final Logger logger = LoggerFactory.getLogger(ExportService.class);
    private static final String EXPORTS_DIR = "exports";
    private static final String CSV_HEADER = "City,Country,Latitude,Longitude,Timezone,Temperature(°C),FeelsLike(°C),Humidity(%),WindSpeed(km/h),Condition,Precipitation(mm),CloudCover(%),Timestamp\n";
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * Exports weather data to a CSV file.
     * 
     * The file is saved in the `exports/` directory with a filename following the pattern:
     * `weather_<city>_<timestamp>.csv`
     * 
     * Example:
     * <pre>
     * ExportService exportService = new ExportService();
     * String filePath = exportService.exportToCSV(weather);
     * // Returns: "exports/weather_Rome_2024-04-12_14-30-45.csv"
     * </pre>
     * 
     * The CSV file contains the following columns:
     * - City, Country, Latitude, Longitude, Timezone
     * - Temperature, FeelsLike, Humidity, WindSpeed
     * - Condition, Precipitation, CloudCover, Timestamp
     * 
     * @param weather the Weather object containing location and weather data to export
     * @return the file path where the CSV was saved
     * @throws IOException if an error occurs while writing to the file
     */
    public String exportToCSV(Weather weather) throws IOException {
        createExportsDirectoryIfNotExists();
        
        LocationData location = weather.getLocation();
        WeatherData weatherData = weather.getCurrentWeather();
        
        String filename = generateFilename(location.getName());
        String filepath = EXPORTS_DIR + File.separator + filename;
        
        try (FileWriter writer = new FileWriter(filepath)) {
            writer.write(CSV_HEADER);
            
            String csvLine = String.format(
                "%s,%s,%.4f,%.4f,%s,%.1f,%.1f,%d,%.1f,%s,%.1f,%d,%s\n",
                location.getName(),
                location.getCountry(),
                location.getLatitude(),
                location.getLongitude(),
                location.getTimezone(),
                weatherData.getTemperature(),
                weatherData.getFeelsLike(),
                weatherData.getHumidity(),
                weatherData.getWindSpeed(),
                weatherData.getWeatherDescription(),
                weatherData.getPrecipitation(),
                weatherData.getCloudCover(),
                weather.getLastUpdate().format(TIMESTAMP_FORMATTER)
            );
            
            writer.write(csvLine);
            logger.info("Weather data exported successfully to: " + filepath);
        }
        
        return filepath;
    }

    /**
     * Creates the exports directory if it doesn't already exist.
     * 
     * @throws IOException if the directory cannot be created
     */
    private void createExportsDirectoryIfNotExists() throws IOException {
        File directory = new File(EXPORTS_DIR);
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new IOException("Failed to create exports directory: " + EXPORTS_DIR);
            }
            logger.info("Created exports directory: " + EXPORTS_DIR);
        }
    }

    /**
     * Generates a unique CSV filename based on the city name and current timestamp.
     * 
     * Filename format: weather_<city>_<timestamp>.csv
     * Example: weather_Rome_2024-04-12_14-30-45.csv
     * 
     * @param cityName the name of the city
     * @return the generated filename
     */
    private String generateFilename(String cityName) {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        return "weather_" + cityName.toLowerCase().replaceAll("\\s+", "_") + "_" + timestamp + ".csv";
    }

    /**
     * Generates a filename for multiple cities based on the first city name and timestamp.
     * 
     * Filename format: weather_<city1>_and_<count>_cities_<timestamp>.csv
     * Example: weather_rome_and_3_cities_2024-04-12_14-30-45.csv
     * 
     * @param firstCityName the name of the first city
     * @param totalCities the total number of cities
     * @return the generated filename
     */
    private String generateFilenameMultiple(String firstCityName, int totalCities) {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        return "weather_" + firstCityName.toLowerCase().replaceAll("\\s+", "_") + 
               "_and_" + totalCities + "_cities_" + timestamp + ".csv";
    }

    /**
     * Exports multiple weather datasets to a single CSV file.
     * 
     * The file is saved in the `exports/` directory with a filename following the pattern:
     * `weather_<first_city>_and_<count>_cities_<timestamp>.csv`
     * 
     * Example:
     * <pre>
     * List<Weather> weatherList = Arrays.asList(rome, paris, london);
     * String filePath = exportService.exportMultipleToCSV(weatherList);
     * // Returns: "exports/weather_rome_and_3_cities_2024-04-12_14-30-45.csv"
     * </pre>
     * 
     * The CSV file contains the following columns:
     * - City, Country, Latitude, Longitude, Timezone
     * - Temperature, FeelsLike, Humidity, WindSpeed
     * - Condition, Precipitation, CloudCover, Timestamp
     * 
     * Each row represents one city's weather data.
     * 
     * @param weatherList list of Weather objects to export
     * @return the file path where the CSV was saved
     * @throws IOException if an error occurs while writing to the file
     */
    public String exportMultipleToCSV(java.util.List<Weather> weatherList) throws IOException {
        if (weatherList == null || weatherList.isEmpty()) {
            throw new IOException("Weather list cannot be null or empty");
        }

        createExportsDirectoryIfNotExists();
        
        String firstCityName = weatherList.get(0).getLocation().getName();
        String filename = generateFilenameMultiple(firstCityName, weatherList.size());
        String filepath = EXPORTS_DIR + File.separator + filename;
        
        try (FileWriter writer = new FileWriter(filepath)) {
            // Write header once
            writer.write(CSV_HEADER);
            
            // Write each city's data as a row
            for (Weather weather : weatherList) {
                LocationData location = weather.getLocation();
                WeatherData weatherData = weather.getCurrentWeather();
                
                String csvLine = String.format(
                    "%s,%s,%.4f,%.4f,%s,%.1f,%.1f,%d,%.1f,%s,%.1f,%d,%s\n",
                    location.getName(),
                    location.getCountry(),
                    location.getLatitude(),
                    location.getLongitude(),
                    location.getTimezone(),
                    weatherData.getTemperature(),
                    weatherData.getFeelsLike(),
                    weatherData.getHumidity(),
                    weatherData.getWindSpeed(),
                    weatherData.getWeatherDescription(),
                    weatherData.getPrecipitation(),
                    weatherData.getCloudCover(),
                    weather.getLastUpdate().format(TIMESTAMP_FORMATTER)
                );
                
                writer.write(csvLine);
            }
            
            logger.info("Weather data for " + weatherList.size() + " cities exported successfully to: " + filepath);
        }
        
        return filepath;
    }
}
