package com.weatherapp;

import com.weatherapp.service.ApiClient;
import com.weatherapp.service.WeatherService;
import com.weatherapp.ui.ConsoleUI;

/**
 * Main application class for the Weather App.
 * 
 * This class serves as the entry point for the application, orchestrating
 * the initialization of services and starting the user interface.
 */
public class App {
    private final ConsoleUI ui;

    /**
     * Constructs a new Weather App instance.
     * 
     * Initializes the WeatherService with an ApiClient and creates a ConsoleUI
     * for user interaction using standard input/output streams.
     */
    public App() {
        WeatherService weatherService = new WeatherService(new ApiClient());
        this.ui = new ConsoleUI(weatherService, System.in, System.out);
    }

    /**
     * Starts the application by running the console user interface.
     * 
     * This method begins the interactive console loop, allowing users to search
     * for cities and retrieve weather information.
     */
    public void run() {
        ui.run();
    }

    /**
     * Main entry point for the Weather Application.
     * 
     * Creates an App instance and starts the application. Catches and logs any
     * fatal exceptions to provide better error reporting.
     * 
     * @param args command-line arguments (currently unused)
     */
    public static void main(String[] args) {
        try {
            App app = new App();
            app.run();
        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
