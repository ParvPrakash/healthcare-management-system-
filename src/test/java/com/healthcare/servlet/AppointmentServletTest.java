package com.healthcare.servlet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression test: the Cancel and Complete buttons post to /appointments/status,
 * which previously had no handler and returned 404.
 */
class AppointmentServletTest {

    @Test
    @DisplayName("CANCELLED and COMPLETED are routed to their actions")
    void routesKnownStatuses() {
        assertEquals("/appointments/cancel", AppointmentServlet.routeForStatus("CANCELLED"));
        assertEquals("/appointments/complete", AppointmentServlet.routeForStatus("completed"));
    }

    @Test
    @DisplayName("Other or missing statuses are rejected")
    void rejectsOtherStatuses() {
        assertNull(AppointmentServlet.routeForStatus("CONFIRMED"));
        assertNull(AppointmentServlet.routeForStatus(null));
        assertNull(AppointmentServlet.routeForStatus("hack"));
    }
}
