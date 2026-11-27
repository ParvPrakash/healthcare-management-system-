package com.healthcare.dao;

import com.healthcare.model.Notification;
import com.healthcare.model.User;
import com.healthcare.util.DBConnection;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Integration tests against the real MySQL database (needs the seeded healthcare_db).
 *
 * <p>Tagged "integration" so the default {@code mvn test} skips them. Run with:
 * {@code mvn test -Dtest.excludedGroups= -Dgroups=integration}</p>
 *
 * <p>These tests never leave data behind: writes happen inside a transaction that is rolled back.</p>
 */
@Tag("integration")
class DaoIntegrationTest {

    @BeforeAll
    static void requireDatabase() {
        boolean up;
        try (Connection c = DBConnection.getConnection()) {
            up = c.isValid(2);
        } catch (Exception e) {
            up = false;
        }
        assumeTrue(up, "MySQL healthcare_db not reachable; skipping integration tests");
    }

    @Test
    @DisplayName("Seeded admin account can be found by email")
    void findsSeededAdmin() throws Exception {
        Optional<User> admin = new UserDaoImpl().findByEmail("admin@carefirst.com");
        assertTrue(admin.isPresent());
        assertEquals("/admin/dashboard", admin.get().getDashboardPath());
    }

    @Test
    @DisplayName("Notification insert inside a transaction is visible, then fully rolled back")
    void transactionRollbackLeavesNoData() throws Exception {
        int adminId = new UserDaoImpl().findByEmail("admin@carefirst.com").orElseThrow().getId();
        String title = "IT-rollback-" + System.nanoTime();

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                new NotificationDaoImpl().saveTransactional(conn, new Notification(adminId, title, "temp", "INFO"));
                assertEquals(1, countByTitle(conn, title), "row visible inside the transaction");
            } finally {
                conn.rollback();
                conn.setAutoCommit(true);
            }
            assertEquals(0, countByTitle(conn, title), "row gone after rollback");
        }
        assertFalse(new NotificationDaoImpl().existsForUserSince(adminId, title, "temp", LocalDate.now()));
    }

    @Test
    @DisplayName("Analytics queries run against the real schema")
    void analyticsQueriesRun() throws Exception {
        AnalyticsDaoImpl dao = new AnalyticsDaoImpl();
        Map<String, Object> overview = dao.getSystemOverviewStats();
        assertFalse(overview.isEmpty());
        assertNotNull(dao.getRevenuePerDay(365));
        assertNotNull(dao.getAppointmentsByStatus());
    }

    private static int countByTitle(Connection conn, String title) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM notifications WHERE title = ?")) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
