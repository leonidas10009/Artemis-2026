package com.limelight.preferences;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Preferences are user-editable (and profile JSON can be restored or imported),
 * so malformed values must never crash the app. These tests cover the safe
 * parsing helpers used by the streaming configuration.
 */
public class PreferenceConfigurationParsingTest {

    @Test
    public void parseIntSafeAcceptsValidValues() {
        assertEquals(60, PreferenceConfiguration.parseIntSafe("60", 0, "test"));
        assertEquals(-3, PreferenceConfiguration.parseIntSafe(" -3 ", 0, "test"));
    }

    @Test
    public void parseIntSafeFallsBackOnInvalidValues() {
        assertEquals(7, PreferenceConfiguration.parseIntSafe("not-a-number", 7, "test"));
        assertEquals(7, PreferenceConfiguration.parseIntSafe("", 7, "test"));
        assertEquals(7, PreferenceConfiguration.parseIntSafe(null, 7, "test"));
        assertEquals(7, PreferenceConfiguration.parseIntSafe("12.5", 7, "test"));
    }

    @Test
    public void parseFloatSafeAcceptsValidValues() {
        assertEquals(60.0f, PreferenceConfiguration.parseFloatSafe("60", 0, "test"), 0.001f);
        assertEquals(59.94f, PreferenceConfiguration.parseFloatSafe(" 59.94 ", 0, "test"), 0.001f);
    }

    @Test
    public void parseFloatSafeRejectsInvalidAndNonFiniteValues() {
        assertEquals(60.0f, PreferenceConfiguration.parseFloatSafe("garbage", 60.0f, "test"), 0.001f);
        assertEquals(60.0f, PreferenceConfiguration.parseFloatSafe("NaN", 60.0f, "test"), 0.001f);
        assertEquals(60.0f, PreferenceConfiguration.parseFloatSafe("Infinity", 60.0f, "test"), 0.001f);
        assertEquals(60.0f, PreferenceConfiguration.parseFloatSafe(null, 60.0f, "test"), 0.001f);
    }
}
