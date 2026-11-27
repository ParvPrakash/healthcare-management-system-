package com.healthcare.model;

import com.healthcare.util.ApiResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests domain model behaviour: polymorphic users, enum parsing and appointment helpers.
 */
class ModelTest {

    @Test
    @DisplayName("Each user type opens its own dashboard (polymorphism)")
    void dashboardsArePolymorphic() {
        List<User> users = List.of(new Admin(), new Doctor(), new Patient());
        assertEquals(List.of("/admin/dashboard", "/doctor/dashboard", "/patient/dashboard"),
                users.stream().map(User::getDashboardPath).toList());
        users.forEach(u -> assertFalse(u.getPermissions().isEmpty()));
    }

    @Test
    @DisplayName("Only ACTIVE users count as active")
    void activeStatus() {
        Patient p = new Patient();
        p.setStatus("active");
        assertTrue(p.isActive());
        p.setStatus("LOCKED");
        assertFalse(p.isActive());
    }

    @Test
    @DisplayName("Enums parse case-insensitively and return null for unknown values")
    void enumParsing() {
        assertEquals(Role.DOCTOR, Role.fromString(" doctor "));
        assertEquals(AppointmentStatus.CANCELLED, AppointmentStatus.fromString("cancelled"));
        assertNull(AppointmentStatus.fromString("unknown"));
        assertNull(Role.fromString(null));
    }

    @Test
    @DisplayName("Video call is offered only for confirmed appointments today or later")
    void videoJoinable() {
        Appointment a = new Appointment();
        a.setId(1);
        a.setStatus(AppointmentStatus.CONFIRMED);
        a.setAppointmentDate(LocalDate.now());
        a.setStartTime(LocalTime.NOON);
        assertTrue(a.isVideoJoinable());
        assertNotNull(a.getVideoRoomUrl());

        a.setAppointmentDate(LocalDate.now().minusDays(1));
        assertFalse(a.isVideoJoinable(), "past appointment");

        a.setAppointmentDate(LocalDate.now().plusDays(2));
        a.setStatus(AppointmentStatus.CANCELLED);
        assertFalse(a.isVideoJoinable(), "cancelled appointment");
    }

    @Test
    @DisplayName("Generic ApiResponse carries data or errors")
    void apiResponse() {
        ApiResponse<Integer> ok = ApiResponse.success("done", 5);
        assertTrue(ok.isSuccess());
        assertEquals(5, ok.getData());
        ApiResponse<Object> err = ApiResponse.error("bad");
        assertFalse(err.isSuccess());
        assertEquals("bad", err.getMessage());
    }
}
