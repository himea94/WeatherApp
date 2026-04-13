package com.weatherapp.ui;


import com.weatherapp.service.ApiClient;
import com.weatherapp.service.WeatherService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ConsoleUITest {

    @Mock
    private WeatherService mockWeatherService;

    @Mock
    private ApiClient mockApiClient;

    private ConsoleUI ui;
    private ByteArrayOutputStream outputStream;

    @Before
    public void setUp() {
        when(mockWeatherService.getApiClient()).thenReturn(mockApiClient);
        outputStream = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(outputStream);
        ui = new ConsoleUI(mockWeatherService, new ByteArrayInputStream("".getBytes()), printStream);
    }

    @Test
    public void testParseCommandWeatherSingleCity() {
        ConsoleUI.Command command = ui.parseCommand("weather Rome");
        assertEquals(ConsoleUI.Command.Type.WEATHER, command.type);
        assertEquals("Rome", command.argument);
    }

    @Test
    public void testParseCommandWeatherMultipleCities() {
        ConsoleUI.Command command = ui.parseCommand("weather Rome,Paris,London");
        assertEquals(ConsoleUI.Command.Type.WEATHER, command.type);
        assertEquals("Rome,Paris,London", command.argument);
    }

    @Test
    public void testParseCommandWeatherWithSpaces() {
        ConsoleUI.Command command = ui.parseCommand("weather New York, Los Angeles");
        assertEquals(ConsoleUI.Command.Type.WEATHER, command.type);
        assertEquals("New York, Los Angeles", command.argument);
    }

    @Test
    public void testParseCommandHelp() {
        ConsoleUI.Command command = ui.parseCommand("help");
        assertEquals(ConsoleUI.Command.Type.HELP, command.type);
        assertNull(command.argument);
    }

    @Test
    public void testParseCommandQuit() {
        ConsoleUI.Command command = ui.parseCommand("quit");
        assertEquals(ConsoleUI.Command.Type.QUIT, command.type);
        assertNull(command.argument);
    }

    @Test
    public void testParseCommandUnknown() {
        ConsoleUI.Command command = ui.parseCommand("invalid");
        assertEquals(ConsoleUI.Command.Type.UNKNOWN, command.type);
        assertNull(command.argument);
    }

    @Test
    public void testHandleWeatherEmptyInput() throws Exception {
        ui.handleWeather("");
        String output = outputStream.toString();
        assertTrue(output.contains("ERROR") || output.isEmpty());
    }

    @Test
    public void testHandleWeatherNullInput() throws Exception {
        ui.handleWeather(null);
        String output = outputStream.toString();
        assertTrue(output.contains("ERROR") || output.isEmpty());
    }
}