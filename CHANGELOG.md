# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Input validation for city names in ConsoleUI and LocationService to handle empty or null inputs.
- Support for Italian language in geocoding API by setting language parameter to "it".
- Unit tests using JUnit and Mockito for model classes, services, and UI components.
- JaCoCo plugin for code coverage analysis.
- CHANGELOG.md to track changes.
- Instructions for running tests and viewing coverage in README.md.
- **Comprehensive Javadoc documentation** for all public methods including:
  - App.main(), App.run(), App constructor
  - Weather.getLocation(), Weather.getCurrentWeather(), Weather.getLastUpdate()
  - WeatherService.getCurrentWeather() with detailed parameter documentation
  - LocationService.searchLocation() with usage examples
  - ConsoleUI methods with example output and error handling documentation
- **Enhanced README.md** with:
  - Interactive usage examples showing complete user interaction flow
  - Expected output for weather queries
  - Error handling examples (city not found, empty input, rate limiting)
  - Available commands documentation
  - Method documentation guide
  - Detailed application flow explanation
- **Fixed unit test issues**:
  - ConsoleUITest now uses @RunWith(MockitoJUnitRunner.class) for proper mock initialization
  - Added @Before setup method with mock WeatherService and ApiClient
  - Fixed NullPointerException errors from passing null to ConsoleUI constructor
  - Updated WeatherDataTest assertion to match actual toString() output format
- **Data Export Feature**:
  - New ExportService class for CSV export functionality with overloaded methods
  - Automatic prompt after displaying weather: "📊 Export weather data to CSV? (Y/n):"
  - User-friendly export workflow integrated into weather command
  - Automatic creation of `exports/` directory for storing CSV files
  - Single city export: `exportToCSV(Weather)` - one row per file
  - Multiple city export: `exportMultipleToCSV(List<Weather>)` - all cities in one file
  - CSV format includes: City, Country, Coordinates, Timezone, Temperature, Humidity, Wind Speed, Condition, Precipitation, Cloud Cover, Timestamp
  - Single city filename: `weather_<city>_<timestamp>.csv`
  - Multiple city filename: `weather_<first_city>_and_<count>_cities_<timestamp>.csv`
  - Examples: `exports/weather_rome_2024-04-12_14-30-45.csv` or `exports/weather_rome_and_3_cities_2024-04-12_14-30-45.csv`
  - Comprehensive error handling for export operations
  - Removed separate export command in favor of interactive prompt
- **Multiple Cities Support**:
  - Weather command now accepts comma-separated city names
  - Example: `weather Rome,Paris,London`
  - All cities' weather displayed in a SINGLE weather information box
  - Visual separator (dashes) between each city's data within the box
  - Easy comparison of weather across multiple locations
  - Export prompt only after all data is fetched and displayed
  - CSV export includes all cities in one file with multiple rows
  - Filenames: `weather_<first_city>_and_<count>_cities_<timestamp>.csv`
  - Example: `exports/weather_rome_and_3_cities_2024-04-12_14-30-45.csv`
  - New method: `ExportService.exportMultipleToCSV()` for batch export
  - New overload: `displayWeatherInfo(List<Weather>)` for unified display

### Changed
- Geocoding API language parameter changed from "en" to "it" for Italian support.
- ConsoleUITest refactored to use proper Mockito annotations and setup methods instead of passing null
- WeatherDataTest assertions updated for better string matching
- Removed export command from HELP_TEXT - now integrated as interactive prompt
- Export feature moved from command to automatic prompt after weather display
- Updated README with new export workflow
- **Internationalization (i18n)**:
  - Changed export prompt from "(S/n)" to "(Y/n)" for English consistency
  - All UI messages now in English for consistency across the application
  - README.md converted to English
  - HELP_TEXT updated to English
- **Multiple Cities Feature**:
  - `weather` command now supports comma-separated cities
  - Example: `weather Rome,Paris,London` fetches all cities and displays in unified view
  - All cities' weather shown in single WEATHER INFORMATION box with dash separators
  - Improved formatting for easy visual comparison across locations
  - Export includes all cities in one CSV file with multiple data rows
- **Enhanced Display**:
  - Refactored handleWeather() to collect all data before display
  - Added displayWeatherInfo(List<Weather>) overload for unified multi-city view
  - Added promptForExport(List<Weather>) overload for batch export
  - Unified visualization improves user experience and data comparison

### Fixed
- Improved error handling for invalid city names.
- Fixed test initialization in ConsoleUITest by properly mocking dependencies
- Fixed assertion in WeatherDataTest.testWeatherDataToString() for humidity percentage format