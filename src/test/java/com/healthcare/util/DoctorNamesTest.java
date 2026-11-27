package com.healthcare.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Regression test for "Dr. Dr. Sarah Jenkins" shown on patient pages.
 */
class DoctorNamesTest {

    @ParameterizedTest(name = "''{0}'' -> ''{1}''")
    @CsvSource({
            "Dr. Sarah Jenkins, Dr. Sarah Jenkins",
            "Sarah Jenkins, Dr. Sarah Jenkins",
            "dr. arjun mehta, dr. arjun mehta",
            "Dr Arjun Mehta, Dr Arjun Mehta",
            "'  Elena Rostova ', Dr. Elena Rostova",
            "Drake Ramoray, Dr. Drake Ramoray"
    })
    @DisplayName("Adds the Dr. title exactly once")
    void addsTitleOnce(String input, String expected) {
        assertEquals(expected, DoctorNames.withTitle(input));
    }

    @ParameterizedTest
    @CsvSource(value = {"''", "'   '"})
    @DisplayName("Blank names give an empty string")
    void blank(String input) {
        assertEquals("", DoctorNames.withTitle(input));
    }
}
