package com.healthcare.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the private video-room links used for telehealth consultations.
 */
class TelehealthLinksTest {

    @Test
    @DisplayName("Doctor and patient get the same link for the same appointment")
    void sameAppointmentSameRoom() {
        assertEquals(TelehealthLinks.roomUrl(42, "s3cret"), TelehealthLinks.roomUrl(42, "s3cret"));
    }

    @Test
    @DisplayName("Each appointment has its own room")
    void differentAppointmentsDifferentRooms() {
        assertNotEquals(TelehealthLinks.roomUrl(42, "s3cret"), TelehealthLinks.roomUrl(43, "s3cret"));
    }

    @Test
    @DisplayName("Room name does not reveal the appointment number and depends on the server secret")
    void roomIsNotGuessable() {
        String url = TelehealthLinks.roomUrl(42, "s3cret");
        assertTrue(url.matches("https://meet\\.jit\\.si/CareFirst-[0-9a-f]{16}"), url);
        assertFalse(url.endsWith("42"));
        assertNotEquals(url, TelehealthLinks.roomUrl(42, "other-secret"));
    }
}
