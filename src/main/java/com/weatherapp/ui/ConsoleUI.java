package com.weatherapp.ui;

import com.weatherapp.exception.ApiException;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.exception.RateLimitException;
import com.weatherapp.model.LocationData;
import com.weatherapp.model.Weather;
import com.weatherapp.model.WeatherData;
import com.weatherapp.service.ExportService;
import com.weatherapp.service.LocationService;
import com.weatherapp.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Console-based UI for the Weather App.
 *
 * Usage example:
 * WeatherService weatherService = new WeatherService(new ApiClient());
 * new ConsoleUI(weatherService, System.in, System.out).run();
 *
 * Dependencies: WeatherService should throw RateLimitException, CityNotFoundException, ApiException.
 * Test example:
 * ByteArrayInputStream in = new ByteArrayInputStream("weather Rome\nquit\n".getBytes());
 * ByteArrayOutputStream out = new ByteArrayOutputStream();
 * PrintStream printStream = new PrintStream(out);
 * // Mock WeatherService
 * new ConsoleUI(mockWeatherService, in, printStream).run();
 */
public class ConsoleUI {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleUI.class);

    private static final String WELCOME_BOX =
        "+========================================================+\n" +
        "|         WELCOME TO WEATHER APP                         |\n" +
        "|     Get real-time weather for any city in the world    |\n" +
        "+========================================================+\n";

    private static final String WEATHER_BOX_HEADER =
        "+========================================================+\n" +
        "|              WEATHER INFORMATION                       |\n" +
        "+========================================================+\n";

    private static final String WEATHER_BOX_FOOTER =
        "+========================================================+\n";

    private static final String HELP_TEXT =
        "Commands:\n" +
        "  weather <city>              - Get weather for a city\n" +
        "  weather <city1>,<city2>...  - Get weather for multiple cities (comma-separated)\n" +
        "  help                        - Show this help\n" +
        "  quit                        - Exit the application\n";

    private final WeatherService weatherService;
    private final LocationService locationService;
    private final ExportService exportService;
    private final Scanner scanner;
    private final PrintStream out;
    private Weather lastWeather;

    /**
     * Constructs a ConsoleUI with the specified weather service and I/O streams.
     * 
     * @param weatherService the WeatherService instance for fetching weather data
     * @param in the InputStream for reading user input (typically System.in)
     * @param out the PrintStream for displaying output (typically System.out)
     */
    public ConsoleUI(WeatherService weatherService, InputStream in, PrintStream out) {
        this.weatherService = weatherService;
        this.locationService = new LocationService(weatherService.getApiClient());
        this.exportService = new ExportService();
        this.scanner = new Scanner(in);
        this.out = out;
        this.lastWeather = null;
    }

    /**
     * Starts the interactive console UI loop.
     * 
     * Displays a welcome message and continuously prompts the user for commands
     * until the user enters 'quit'. Commands are parsed and handled accordingly.
     */
    public void run() {
        printWelcome();
        boolean running = true;
        while (running) {
            String line = readLine("Enter command (or 'help'): ");
            Command command = parseCommand(line);
            running = handleCommand(command);
        }
    }

    /**
     * Displays the welcome message with application header.
     * 
     * Clears the screen and prints a formatted welcome box with instructions.
     */
    public void printWelcome() {
        clearScreen();
        out.println("\n" + WELCOME_BOX + "\n");
    }

    /**
     * Reads a line of user input with the specified prompt.
     * 
     * @param prompt the message to display before reading input
     * @return the trimmed user input (whitespace removed from start and end)
     */
    public String readLine(String prompt) {
        out.print(prompt);
        String input = scanner.nextLine().trim();
        logger.debug("User input: " + input);
        return input;
    }

    /**
     * Parses a command string into a Command object.
     * 
     * Supported commands:
     * <ul>
     *   <li>"weather &lt;city&gt;" - fetches weather for the specified city</li>
     *   <li>"help" - displays available commands</li>
     *   <li>"quit" - exits the application</li>
     * </ul>
     * 
     * @param line the raw command string entered by the user
     * @return a Command object with type and optional argument, or Command.UNKNOWN if invalid
     */
    public Command parseCommand(String line) {
        if (line.isEmpty()) {
            return Command.UNKNOWN;
        }
        String[] parts = line.split("\\s+", 2);
        String cmd = parts[0].toLowerCase();
        switch (cmd) {
            case "weather":
                return parts.length > 1 ? new Command(Command.Type.WEATHER, parts[1]) : Command.UNKNOWN;
            case "help":
                return new Command(Command.Type.HELP, null);
            case "quit":
                return new Command(Command.Type.QUIT, null);
            default:
                return Command.UNKNOWN;
        }
    }

    /**
     * Handles the execution of a parsed command.
     * 
     * @param command the Command to execute
     * @return true if the application should continue running, false if the user quit
     */
    public boolean handleCommand(Command command) {
        switch (command.type) {
            case WEATHER:
                handleWeather(command.argument);
                return true;
            case HELP:
                out.println(HELP_TEXT);
                return true;
            case QUIT:
                out.println("Thank you for using Weather App. Goodbye!");
                return false;
            default:
                out.println("Unknown command. Type 'help' for available commands.");
                return true;
        }
    }

    /**
     * Handles the weather command: searches for a city location and displays its current weather.
     * 
     * Supports single or multiple cities separated by commas.
     * Examples:
     * - "weather Rome" (single city)
     * - "weather Rome,Paris,London" (multiple cities)
     * 
     * Process:
     * <ol>
     *   <li>Validates the city name (cannot be empty)</li>
     *   <li>Searches for the city location using LocationService</li>
     *   <li>Fetches current weather data using WeatherService</li>
     *   <li>Displays formatted weather information</li>
     *   <li>Stores the weather data for potential export (last city)</li>
     *   <li>Prompts for export to CSV</li>
     * </ol>
     * 
     * Handles exceptions gracefully, displaying user-friendly error messages:
     * - CityNotFoundException: "ERROR: City not found"
     * - RateLimitException: "ERROR: Rate limit exceeded"
     * - ApiException: "ERROR: [API error details]"
     * 
     * Example output:
     * <pre>
     * ?? Searching for Rome...
     * ?? Fetching weather data...
     * +========================================================+
     * |              WEATHER INFORMATION                       |
     * +========================================================+
     * === Weather Information ===
     * Location: Rome, Italy
     * Temperature: 20.0°C
     * Humidity: 70%
     * Wind Speed: 5.0 km/h
     * Condition: Clear sky
     * +========================================================+
     * </pre>
     * 
     * @param citiesInput the name of the city/cities to fetch weather for (comma-separated for multiple)
     */
    public void handleWeather(String citiesInput) {
        if (citiesInput == null || citiesInput.trim().isEmpty()) {
            out.println("\n❌ ERROR: City name cannot be empty. Please provide a valid city name.");
            return;
        }

        // Check if multiple cities (comma-separated)
        String[] cityNames = citiesInput.split(",");
        boolean isMultiple = cityNames.length > 1;
        java.util.List<Weather> weatherList = new java.util.ArrayList<>();

        if (isMultiple) {
            out.println("\n📍 Fetching weather for " + cityNames.length + " cities...\n");
        }

        // Fetch all weather data first
        for (String cityName : cityNames) {
            String city = cityName.trim();
            if (city.isEmpty()) {
                continue;
            }
            
            try {
                out.println("🔍 Searching for " + city + "...");
                LocationData location = locationService.searchLocation(city);
                out.println("🔍 Fetching weather data...");
                WeatherData weatherData = weatherService.getCurrentWeather(location.getLatitude(), location.getLongitude(), location.getTimezone());
                Weather weather = new Weather(location, weatherData);
                weatherList.add(weather);
            } catch (CityNotFoundException e) {
                out.println("\n❌ ERROR: City not found: " + city);
                logger.warn("City not found: {}", city);
            } catch (RateLimitException e) {
                out.printf("\n❌ ERROR: Rate limit exceeded. Try again in %d seconds.%n", e.getRetryAfter());
                logger.warn("Rate limit for city {}: retryAfter={}", city, e.getRetryAfter());
            } catch (ApiException e) {
                out.println("\n❌ ERROR: " + e.getMessage());
                logger.error("API error for city {}: {}", city, e.getMessage(), e);
            } catch (Exception e) {
                out.println("\n❌ ERROR: An unexpected error occurred.");
                logger.error("Unexpected error for city {}", city, e);
            }
        }

        // Display all weather in one box
        if (!weatherList.isEmpty()) {
            displayWeatherInfo(weatherList);
            this.lastWeather = weatherList.get(weatherList.size() - 1);
            promptForExport(weatherList);
        }
    }

    /**
     * Prompts the user to export multiple weather datasets to a single CSV file.
     * 
     * @param weatherList list of Weather objects to export
     */
    private void promptForExport(java.util.List<Weather> weatherList) {
        String response = readLine("\n📊 Export weather data to CSV? (Y/n): ").trim().toLowerCase();
        if (response.isEmpty() || response.equals("y") || response.equals("yes")) {
            try {
                String filePath = exportService.exportMultipleToCSV(weatherList);
                out.println("✅ SUCCESS: Weather data exported to: " + filePath);
                logger.info("Weather data exported successfully to: " + filePath);
            } catch (Exception e) {
                out.println("❌ ERROR: Failed to export weather data: " + e.getMessage());
                logger.error("Export failed: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * Handles the export command: exports weather data for a city to a CSV file.
     * 
     * If a city name is provided, fetches its weather and exports immediately.
     * If no city is provided, uses the last retrieved weather data if available.
     * 
     * Example usage:
     * <pre>
     * Enter command (or 'help'): export Rome
     * 📊 Exporting weather data for Rome...
     * ✅ SUCCESS: Weather data exported to: exports/weather_rome_2024-04-12_14-30-45.csv
     * </pre>
     * 
     * Example CSV file content:
     * <pre>
     * City,Country,Latitude,Longitude,Timezone,Temperature(°C),FeelsLike(°C),Humidity(%),WindSpeed(km/h),Condition,Precipitation(mm),CloudCover(%),Timestamp
     * Rome,Italy,41.9028,12.4964,Europe/Rome,20.0,18.5,70,5.0,Clear sky,0.0,25,2024-04-12T14:30:45
     * </pre>
     * 
     * @param city the name of the city to export (optional if weather was recently fetched)
     */
    public void handleExport(String city) {
        Weather weatherToExport = null;
        
        if (city != null && !city.trim().isEmpty()) {
            try {
                out.println("\n📊 Exporting weather data for " + city + "...");
                LocationData location = locationService.searchLocation(city);
                WeatherData weatherData = weatherService.getCurrentWeather(location.getLatitude(), location.getLongitude(), location.getTimezone());
                weatherToExport = new Weather(location, weatherData);
            } catch (Exception e) {
                out.println("\n❌ ERROR: Failed to fetch weather for export: " + e.getMessage());
                logger.error("Export error for city {}: {}", city, e.getMessage(), e);
                return;
            }
        } else if (lastWeather != null) {
            weatherToExport = lastWeather;
            out.println("\n📊 Exporting last retrieved weather data...");
        } else {
            out.println("\n❌ ERROR: No weather data available. Please fetch weather first using 'weather <city>'.");
            return;
        }
        
        try {
            String filePath = exportService.exportToCSV(weatherToExport);
            out.println("✅ SUCCESS: Weather data exported to: " + filePath);
            logger.info("Weather data exported successfully to: " + filePath);
        } catch (Exception e) {
            out.println("\n❌ ERROR: Failed to export weather data: " + e.getMessage());
            logger.error("Export failed: {}", e.getMessage(), e);
        }
    }

    /**
     * Displays formatted weather information to the user.
     * 
     * Clears the screen and displays weather data within a formatted box,
     * including location, temperature, humidity, wind speed, and weather condition.
     * 
     * @param weather the Weather object containing location and current weather data
     */
    public void displayWeatherInfo(Weather weather) {
        clearScreen();
        out.println("\n" + WEATHER_BOX_HEADER);
        out.println(weather.toString());
        out.println(WEATHER_BOX_FOOTER);
    }

    /**
     * Displays multiple weather information datasets in a single formatted view.
     * 
     * Shows all cities' weather data within one weather information box for easy comparison.
     * Each city's data is clearly separated and displayed with all relevant information.
     * 
     * @param weatherList list of Weather objects to display
     */
    public void displayWeatherInfo(java.util.List<Weather> weatherList) {
        clearScreen();
        out.println("\n" + WEATHER_BOX_HEADER);
        
        for (int i = 0; i < weatherList.size(); i++) {
            Weather weather = weatherList.get(i);
            out.println(weather.toString());
            
            // Add separator between cities except after the last one
            if (i < weatherList.size() - 1) {
                out.println("\n" + "-".repeat(56) + "\n");
            }
        }
        
        out.println(WEATHER_BOX_FOOTER);
    }

    private void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                out.print("\033[H\033[2J");
                out.flush();
            }
        } catch (Exception e) {
            out.println("\n\n\n\n\n");
        }
    }

    public static class Command {
        public enum Type { WEATHER, HELP, QUIT, UNKNOWN }
        public final Type type;
        public final String argument;

        public Command(Type type, String argument) {
            this.type = type;
            this.argument = argument;
        }

        public static final Command UNKNOWN = new Command(Type.UNKNOWN, null);
    }
}
