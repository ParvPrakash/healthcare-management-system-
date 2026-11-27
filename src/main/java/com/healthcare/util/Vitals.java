package com.healthcare.util;

/**
 * Formats free-text vital signs for display.
 *
 * <p>Doctors may type "70" or "70 bpm". The unit is added only to bare numbers,
 * which avoids output such as "70 bpm bpm".</p>
 */
public final class Vitals {
    private Vitals() {}

    /** Appends the unit when the value is only a number (or a reading like "120/80"). */
    public static String withUnit(String value, String unit) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String v = value.trim();
        return v.matches("[0-9]+([./][0-9]+)?") ? v + " " + unit : v;
    }
}
