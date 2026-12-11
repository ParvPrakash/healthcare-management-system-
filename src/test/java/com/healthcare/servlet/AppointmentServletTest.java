package com.healthcare.servlet;

import com.healthcare.model.Admin;
import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentServletTest {

    /**
     * Regression test: the Cancel and Complete buttons post to /appointments/status,
     * which previously had no handler and returned 404.
     */
    @Nested
    class StatusRoute {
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

    /**
     * Regression test: /appointments/pdf used to return any patient's medical summary
     * to anyone, even without logging in.
     */
    @Nested
    class SummaryAccess {
        // ids above 127 on purpose: comparing boxed Integers with == would fail here
        private final Appointment appointment = appointment(1001, 2002);

        @Test
        @DisplayName("The patient and doctor of the appointment can download it")
        void ownersAllowed() {
            assertTrue(AppointmentServlet.canViewSummary(user(new Patient(), 1001), appointment));
            assertTrue(AppointmentServlet.canViewSummary(user(new Doctor(), 2002), appointment));
        }

        @Test
        @DisplayName("Admins can download any summary")
        void adminAllowed() {
            assertTrue(AppointmentServlet.canViewSummary(user(new Admin(), 1), appointment));
        }

        @Test
        @DisplayName("Other patients, other doctors and anonymous users are blocked")
        void othersBlocked() {
            assertFalse(AppointmentServlet.canViewSummary(user(new Patient(), 1002), appointment));
            assertFalse(AppointmentServlet.canViewSummary(user(new Doctor(), 2003), appointment));
            assertFalse(AppointmentServlet.canViewSummary(null, appointment));
        }

        private Appointment appointment(int patientId, int doctorId) {
            Appointment a = new Appointment();
            a.setPatientId(patientId);
            a.setDoctorId(doctorId);
            return a;
        }

        private User user(User u, int id) {
            u.setId(id);
            return u;
        }
    }

    @Test
    @DisplayName("Touching someone else's appointment answers 403, other errors keep their code")
    void forbiddenStatus() {
        assertEquals(403, AppointmentServlet.statusFor(new com.healthcare.exception.AccessDeniedException("no"), 400));
        assertEquals(409, AppointmentServlet.statusFor(new IllegalStateException("x"), 409));
    }

    @Test
    @DisplayName("/admin/db-test is switched off when APP_ENV is production")
    void dbTestOffInProduction() {
        assertTrue(DbTestServlet.isProduction("production"));
        assertTrue(DbTestServlet.isProduction("PROD"));
        assertFalse(DbTestServlet.isProduction(null));
        assertFalse(DbTestServlet.isProduction("development"));
    }
}
