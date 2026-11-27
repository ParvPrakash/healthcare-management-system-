package com.healthcare.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Regression test for "70 bpm bpm" and "98.5 F °F" in the prescription PDF. */
class VitalsTest {

    @ParameterizedTest(name = "''{0}'' + {1} -> ''{2}''")
    @CsvSource({
            "70, bpm, 70 bpm",
            "70 bpm, bpm, 70 bpm",
            "98.5, °F, 98.5 °F",
            "98.5 F, °F, 98.5 F",
            "120/78, mmHg, 120/78 mmHg",
            "120/78 mmHg, mmHg, 120/78 mmHg",
            "'', bpm, ''"
    })
    @DisplayName("Adds the unit only to bare numbers")
    void addsUnitOnlyWhenMissing(String value, String unit, String expected) {
        assertEquals(expected, Vitals.withUnit(value, unit));
    }
}
