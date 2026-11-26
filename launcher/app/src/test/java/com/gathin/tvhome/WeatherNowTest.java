package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class WeatherNowTest {
    @Test
    public void clearSkyIsSunByDayAndMoonByNight() {
        assertEquals("☀️", WeatherNow.emoji(0, true));
        assertEquals("🌙", WeatherNow.emoji(0, false));
    }

    @Test
    public void codesFallIntoTheirFamilies() {
        assertEquals("🌫️", WeatherNow.emoji(45, true));
        assertEquals("🌧️", WeatherNow.emoji(53, true));
        assertEquals("🌧️", WeatherNow.emoji(81, false));
        assertEquals("🌨️", WeatherNow.emoji(73, true));
        assertEquals("⛈️", WeatherNow.emoji(96, true));
        assertEquals("☁️", WeatherNow.emoji(3, true));
        assertEquals("☁️", WeatherNow.emoji(42, true));   // unknown code: plain cloud
    }

    @Test
    public void textIsEmojiDegreesThenPlace() {
        assertEquals("⛅  12° - Roma", WeatherNow.text(12, 2, true, " Roma "));
        assertEquals("☁️  -3°", WeatherNow.text(-3, 3, false, null));
        assertEquals("☁️  -3°", WeatherNow.text(-3, 3, false, "  "));
    }
}
