package com.healthcare.service;

import com.healthcare.exception.AppointmentConflictException;
import com.healthcare.util.DBConnection;
import org.junit.jupiter.api.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Simultaneous bookings against the real MySQL database.
 *
 * <p>Each test makes its own time slot (year 2099, so it never meets real data) and deletes
 * it, with every appointment, notification and audit row the bookings wrote, afterwards.
 * Run with {@code mvn test -Dtest.excludedGroups= -Dgroups=integration}.</p>
 */
@Tag("integration")
class ConcurrentBookingIntegrationTest {
    private static final Date FAR_DATE = Date.valueOf("2099-01-01");

    private static int doctorId;
    private static final List<Integer> patientIds = new ArrayList<>();
    private int slotId;

    @BeforeAll
    static void requireDatabase() {
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT id FROM doctors ORDER BY id LIMIT 1")) {
                assumeTrue(rs.next(), "no seeded doctor");
                doctorId = rs.getInt(1);
            }
            try (ResultSet rs = st.executeQuery("SELECT id FROM patients ORDER BY id LIMIT 8")) {
                while (rs.next()) patientIds.add(rs.getInt(1));
            }
            assumeTrue(patientIds.size() >= 2, "need at least two seeded patients");
        } catch (Exception e) {
            assumeTrue(false, "MySQL healthcare_db not reachable; skipping integration tests: " + e.getMessage());
        }
    }

    /** A free slot of our own, on its own connection (not the pool the service uses). */
    @BeforeEach
    void createSlot() throws Exception {
        try (Connection c = rawConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO time_slots (doctor_id, slot_date, start_time, end_time, is_booked) VALUES (?, ?, ?, ?, FALSE)",
                     Statement.RETURN_GENERATED_KEYS)) {
            int minute = ThreadLocalRandom.current().nextInt(0, 24 * 60 - 30);
            ps.setInt(1, doctorId);
            ps.setDate(2, FAR_DATE);
            ps.setTime(3, Time.valueOf(java.time.LocalTime.of(minute / 60, minute % 60)));
            ps.setTime(4, Time.valueOf(java.time.LocalTime.of(minute / 60, minute % 60).plusMinutes(30)));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                slotId = keys.getInt(1);
            }
        }
    }

    @AfterEach
    void deleteEverythingWeWrote() throws Exception {
        try (Connection c = rawConnection()) {
            exec(c, "DELETE FROM audit_logs WHERE details LIKE ?", "%for slot #" + slotId);
            exec(c, "DELETE FROM audit_logs WHERE action = 'CANCEL_APPOINTMENT' AND details LIKE ?", "%(Reason: IT cancel)");
            exec(c, "DELETE FROM notifications WHERE message LIKE ?", "%2099-01-01%");
            exec(c, "DELETE FROM appointments WHERE slot_id = ?", slotId);
            exec(c, "DELETE FROM time_slots WHERE id = ?", slotId);
        }
    }

    @Test
    @DisplayName("Eight patients book the same slot at the same moment: exactly one wins")
    void simultaneousBookingsOneWinner() throws Exception {
        int n = patientIds.size();
        ExecutorService pool = Executors.newFixedThreadPool(n);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger booked = new AtomicInteger(), conflicts = new AtomicInteger();
        List<Future<?>> runs = new ArrayList<>();

        for (int patientId : patientIds) {
            runs.add(pool.submit(() -> {
                start.await();
                try {
                    new AppointmentService().bookAppointment(patientId, doctorId, slotId, "IT concurrency", "127.0.0.1");
                    booked.incrementAndGet();
                } catch (AppointmentConflictException expected) {
                    conflicts.incrementAndGet();
                }
                return null;
            }));
        }
        start.countDown();
        for (Future<?> f : runs) f.get(30, TimeUnit.SECONDS); // any other exception fails the test
        pool.shutdown();

        assertEquals(1, booked.get(), "one booking succeeds");
        assertEquals(n - 1, conflicts.get(), "everyone else gets a conflict");
        assertEquals(1, appointmentsForSlot(), "one appointment row in the database");
        assertTrue(slotIsBooked(), "slot marked booked");
    }

    @Test
    @DisplayName("A cancelled slot can be booked again by another patient")
    void cancelledSlotCanBeRebooked() throws Exception {
        AppointmentService service = new AppointmentService();
        com.healthcare.model.Patient first = new com.healthcare.model.Patient();
        first.setId(patientIds.get(0));

        var appt = service.bookAppointment(first.getId(), doctorId, slotId, "IT first", "127.0.0.1");
        service.cancelAppointment(appt.getId(), "IT cancel", first, "127.0.0.1");
        assertFalse(slotIsBooked(), "cancelling frees the slot");

        assertNotNull(service.bookAppointment(patientIds.get(1), doctorId, slotId, "IT second", "127.0.0.1"));
        assertTrue(slotIsBooked());
        assertEquals(2, appointmentsForSlot(), "the cancelled row stays as history next to the new one");
    }

    /**
     * Another app instance (its own database connection, outside this JVM's slot lock) holds the
     * slot row with SELECT ... FOR UPDATE and books it. Our booking must wait on the row lock, then
     * see the slot taken, instead of double-booking.
     */
    @Test
    @DisplayName("A booking from another connection holds the row lock: ours waits, then gets a conflict")
    void otherInstanceHoldsRowLock() throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try (Connection other = rawConnection()) {
            other.setAutoCommit(false);
            try (PreparedStatement lock = other.prepareStatement("SELECT is_booked FROM time_slots WHERE id = ? FOR UPDATE")) {
                lock.setInt(1, slotId);
                lock.executeQuery().close();
            }

            Future<?> ours = pool.submit(() -> {
                new AppointmentService().bookAppointment(patientIds.get(0), doctorId, slotId, "IT row lock", "127.0.0.1");
                return null;
            });
            Thread.sleep(700);
            assertFalse(ours.isDone(), "our booking must be blocked on the other connection's row lock");

            exec(other, "UPDATE time_slots SET is_booked = TRUE WHERE id = ?", slotId);
            other.commit();

            ExecutionException result = assertThrows(ExecutionException.class, () -> ours.get(30, TimeUnit.SECONDS));
            assertInstanceOf(AppointmentConflictException.class, result.getCause());
        } finally {
            pool.shutdownNow();
        }
        assertEquals(0, appointmentsForSlot(), "no appointment was written by the losing booking");
    }

    private static Connection rawConnection() throws SQLException {
        return DriverManager.getConnection(DBConnection.getJdbcUrl(), DBConnection.getUsername(), DBConnection.getPassword());
    }

    private static void exec(Connection c, String sql, Object arg) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, arg);
            ps.executeUpdate();
        }
    }

    private int appointmentsForSlot() throws SQLException {
        try (Connection c = rawConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM appointments WHERE slot_id = ?")) {
            ps.setInt(1, slotId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private boolean slotIsBooked() throws SQLException {
        try (Connection c = rawConnection();
             PreparedStatement ps = c.prepareStatement("SELECT is_booked FROM time_slots WHERE id = ?")) {
            ps.setInt(1, slotId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        }
    }
}
