package com.healthcare.util;

/**
 * Formats doctor names consistently.
 *
 * <p>Seeded doctors are stored as "Dr. Sarah Jenkins", while an admin may add a doctor as
 * just "Sarah Jenkins". Views call this helper instead of hard-coding "Dr. ", which
 * previously produced "Dr. Dr. Sarah Jenkins".</p>
 */
public final class DoctorNames {
    private DoctorNames() {}

    /** Returns the name with exactly one "Dr." title in front. */
    public static String withTitle(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        String trimmed = name.trim();
        String lower = trimmed.toLowerCase();
        if (lower.startsWith("dr. ") || lower.startsWith("dr ")) {
            return trimmed;
        }
        return "Dr. " + trimmed;
    }
}
