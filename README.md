# Weather App

A simple Java application that retrieves real-time weather data from any city in the world.

## Features

- 🌍 City search using Open-Meteo Geocoding API
- 🌤️ Real-time weather data retrieval
- 💨 Information on temperature, humidity, and wind speed
- 🌧️ Data on precipitation and cloud coverage
- 📱 User-friendly console interface
- 📊 Structured logging

## Requirements

- Java 11 or higher
- Maven 3.6+
- Internet connection (for API access)

## Installation

```bash
# Clone the repository
git clone https://github.com/yourusername/weatherapp.git
cd weatherapp

# Build the project
mvn clean compile
````

## Usage

### Con Maven

```bash
# Compilare e eseguire
mvn clean package
java -jar target/weatherapp-1.0.0.jar

# Oppure eseguire direttamente
mvn clean compile exec:java@run
```

### With VS Code

1. Open the project in VS Code
2. Install the extension "Extension Pack for Java"
3. Press Ctrl+Shift+D and select "Run" or "Debug"

### Interactive Usage Example

When you start the application, you will see:

```
+========================================================+
|         WELCOME TO WEATHER APP                         |
|     Get real-time weather for any city in the world    |
+========================================================+

Enter command (or 'help'): weather Rome
```

**Expected output:**

```
🔍  Searching for Rome...
🔍  Fetching weather data...

+========================================================+
|              WEATHER INFORMATION                       |
+========================================================+

=== Weather Information ===
Location: Rome, Italy
Time Zone: Europe/Rome
Last Update: 2024-04-12T14:30:45.123

Temperature: 20.0°C
Feels Like: 18.5°C
Humidity: 70%
Wind Speed: 5.0 km/h
Weather: Clear sky
Precipitation: 0.0 mm
Cloud Cover: 25%

+========================================================+

Enter command (or 'help'): 
```

### Available Commands

```
weather <city>              - Get weather for a single city
                              Example: "weather London"
weather <city1>,<city2>...  - Get weather for multiple cities (comma-separated)
                              Example: "weather Rome,Paris,London"
help                        - Show available commands
quit                        - Exit the application
```

### Command Examples

```
Enter command (or 'help'): weather Paris
# Shows weather for Paris
# Prompts: "📊 Export weather data to CSV? (Y/n):"

Enter command (or 'help'): weather Rome,London,Tokyo
# Shows weather for Rome
# Shows weather for London
# Shows weather for Tokyo
# Prompts for export after the last city

Enter command (or 'help'): weather "New York"
# Shows weather for New York (use quotes for city names with spaces)

Enter command (or 'help'): help
# Shows list of available commands

Enter command (or 'help'): quit
# Exit the application
```

### Data Export to CSV

The application automatically exports weather data to CSV format **after displaying weather**.

**Usage flow:**

```
Enter command (or 'help'): weather Rome
🔍 Searching for Rome...
🔍 Fetching weather data...

+========================================================+
|              WEATHER INFORMATION                       |
+========================================================+

=== Weather Information ===
Location: Rome, Italy
Temperature: 20.0°C
...

+========================================================+

📊 Export weather data to CSV? (Y/n): y
✅ SUCCESS: Weather data exported to: exports/weather_rome_2024-04-12_14-30-45.csv
```

**Multiple cities export:**

```
Enter command (or 'help'): weather Rome,Paris,London
📍 Fetching weather for 3 cities...

🔍 Searching for Rome...
🔍 Fetching weather data...
🔍 Searching for Paris...
🔍 Fetching weather data...
🔍 Searching for London...
🔍 Fetching weather data...

+========================================================+
|              WEATHER INFORMATION                       |
+========================================================+

=== Weather Information ===
Location: Rome, Italy
Temperature: 20.0°C
Humidity: 70%
Wind Speed: 5.0 km/h
Condition: Clear sky

========================================================

=== Weather Information ===
Location: Paris, France
Temperature: 18.0°C
Humidity: 65%
Wind Speed: 4.0 km/h
Condition: Partly cloudy

========================================================

=== Weather Information ===
Location: London, United Kingdom
Temperature: 15.0°C
Humidity: 75%
Wind Speed: 6.0 km/h
Condition: Overcast

+========================================================+

📊 Export weather data to CSV? (Y/n): y
✅ SUCCESS: Weather data exported to: exports/weather_rome_and_3_cities_2024-04-12_14-30-45.csv
```

**CSV File Format (Multiple Cities):**

File: `exports/weather_rome_and_3_cities_2024-04-12_14-30-45.csv`

```
City,Country,Latitude,Longitude,Timezone,Temperature(°C),FeelsLike(°C),Humidity(%),WindSpeed(km/h),Condition,Precipitation(mm),CloudCover(%),Timestamp
Rome,Italy,41.9028,12.4964,Europe/Rome,20.0,18.5,70,5.0,Clear sky,0.0,25,2024-04-12T14:30:45
Paris,France,48.8566,2.3522,Europe/Paris,18.0,17.0,65,4.0,Partly cloudy,0.0,45,2024-04-12T14:30:45
London,United Kingdom,51.5074,-0.1278,Europe/London,15.0,14.0,75,6.0,Overcast,0.0,80,2024-04-12T14:30:45
```

**How to use CSV files:**

* Open with Microsoft Excel, Google Sheets, LibreOffice Calc
* Import into databases (MySQL, PostgreSQL, SQLite)
* Analyze with Python/Pandas for weather statistics
* Create charts for weather trend analysis

### Error Handling

The application handles various error scenarios in a user-friendly way:

**City not found:**

```
Enter command (or 'help'): weather XyzNotACity
🔍 Searching for XyzNotACity...
❌ ERROR: City not found: XyzNotACity
```

**Empty input:**

```
Enter command (or 'help'): weather 
❌ ERROR: City name cannot be empty. Please provide a valid city name.
```

**API rate limit exceeded:**

```
❌ ERROR: Rate limit exceeded. Try again in 60 seconds.
```

**Export without available data:**

```
Enter command (or 'help'): export
❌ ERROR: No weather data available. Please fetch weather first using 'weather <city>'.
```

## Project Structure

```
weatherapp/
├── src/
│   ├── main/
│   │   ├── java/com/weatherapp/
│   │   │   ├── App.java                    # Entry point
│   │   │   ├── model/
│   │   │   │   ├── Weather.java            # Main class
│   │   │   │   ├── WeatherData.java        # Weather data
│   │   │   │   └── LocationData.java       # Location data
│   │   │   ├── service/
│   │   │   │   ├── ApiClient.java          # HTTP client
│   │   │   │   ├── LocationService.java    # Location service
│   │   │   │   └── WeatherService.java     # Weather service
│   │   │   ├── ui/
│   │   │   │   └── ConsoleUI.java          # Console interface
│   │   │   └── exception/
│   │   │       ├── ApiException.java
│   │   │       ├── CityNotFoundException.java
│   │   │       └── RateLimitException.java
│   │   └── resources/
│   │       └── logback.xml                 # Logging configuration
│   └── test/
│       └── java/com/weatherapp/            # Unit tests
├── pom.xml                                 # Maven configuration
└── README.md                               # This file
```

## Testing & Coverage

The project includes unit tests using JUnit and Mockito to ensure code quality.

### Test execution

```bash
# Run all tests
mvn test

# Run tests with coverage report
mvn test jacoco:report
```

### View Coverage

After running `mvn test jacoco:report`, open the file `target/site/jacoco/index.html` in your browser to view the detailed code coverage report.

The overall coverage can be seen in the JaCoCo summary.

### Test Dependencies

* **JUnit 4.13.2** - Unit testing framework
* **Mockito 4.11.0** - Mocking dependencies in tests

## Code Documentation

The project includes full Javadoc for all public methods. To generate HTML documentation:

```bash
mvn javadoc:javadoc
```

The documentation will be available at `target/site/apidocs/index.html`.

### Main Documented Methods

* **App.main()** - Application entry point with exception handling
* **WeatherService.getCurrentWeather()** - Retrieves weather data for specific coordinates
* **LocationService.searchLocation()** - Searches location by city name
* **ConsoleUI.run()** - Starts the interactive CLI loop
* **ConsoleUI.handleWeather()** - Handles weather search and display

## APIs Used

* **Open-Meteo Geocoding API**: For city search

  * Endpoint: `https://geocoding-api.open-meteo.com/v1/search`
* **Open-Meteo Weather API**: For weather data

  * Endpoint: `https://api.open-meteo.com/v1/forecast`

## Application Flow

1. The user starts the application (App.main())
2. The welcome menu is displayed
3. The user enters a city name
4. LocationService searches the city via the Geocoding API
5. WeatherService retrieves weather data for the coordinates found
6. Data is formatted and displayed via ConsoleUI
7. The user can search another city or exit
8. The application closes using "quit"

## Supported WMO Codes

The application supports a wide range of WMO weather codes, including:

* 0: Clear sky
* 1-3: Cloudy
* 45, 48: Fog
* 51-65: Precipitation (drizzle, rain)
* 71-86: Snow
* 95-99: Thunderstorm

## Error Handling

The application handles:

* City not found
* Network errors
* Malformed API responses
* Empty input
* API rate limits

## Logging

Logs are saved in `logs/weatherapp.log` and also displayed in the console.

## Future Improvements

* [ ] Weather forecast support (5-7 days)
* [x] Multi-city imput 
* [x] CSV export
* [ ] JSON export
* [ ] Cache
* [ ] Weather alert notifications
* [ ] Multi-language support

## License

MIT License

## Author
Himea94
Weather App is a fun educational project!
