package com.healthcare.service;

import com.healthcare.dao.AuditDao;
import com.healthcare.dao.PatientDao;
import com.healthcare.dao.UserDao;
import com.healthcare.exception.AuthenticationException;
import com.healthcare.model.Patient;
import com.healthcare.model.User;
import com.healthcare.util.PasswordUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests login rules: wrong passwords, locked and disabled accounts, and audit logging.
 * DAOs are mocked, so no database is needed.
 */
class AuthServiceTest {
    private static String hash;
    private UserDao userDao;
    private AuditDao auditDao;
    private AuthService service;

    @BeforeAll
    static void hashOnce() {
        hash = PasswordUtil.hashPassword("Patient@123");
    }

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);
        auditDao = mock(AuditDao.class);
        service = new AuthService(userDao, mock(PatientDao.class), auditDao);
    }

    private User patient(String status) {
        Patient p = new Patient();
        p.setId(7);
        p.setEmail("rahul@carefirst.com");
        p.setPasswordHash(hash);
        p.setStatus(status);
        return p;
    }

    @Test
    @DisplayName("Correct email and password logs the user in and resets failed attempts")
    void successfulLogin() throws Exception {
        when(userDao.findByEmail("rahul@carefirst.com")).thenReturn(Optional.of(patient("ACTIVE")));

        User user = service.login("  rahul@carefirst.com ", "Patient@123", "127.0.0.1");

        assertEquals(7, user.getId());
        verify(userDao).resetFailedLogins("rahul@carefirst.com");
        verify(auditDao).logAction(eq(7), eq("LOGIN_SUCCESS"), anyString(), eq("127.0.0.1"));
    }

    @Test
    @DisplayName("Wrong password is rejected and counted as a failed attempt")
    void wrongPassword() throws Exception {
        when(userDao.findByEmail(anyString())).thenReturn(Optional.of(patient("ACTIVE")));

        AuthenticationException e = assertThrows(AuthenticationException.class,
                () -> service.login("rahul@carefirst.com", "wrong", "1.2.3.4"));

        assertEquals("Invalid email or password", e.getMessage());
        verify(userDao).recordFailedLogin("rahul@carefirst.com");
        verify(auditDao).logAction(eq(7), eq("LOGIN_FAILED"), anyString(), eq("1.2.3.4"));
    }

    @Test
    @DisplayName("Unknown email gives the same message as a wrong password (no account enumeration)")
    void unknownEmail() throws Exception {
        when(userDao.findByEmail(anyString())).thenReturn(Optional.empty());

        AuthenticationException e = assertThrows(AuthenticationException.class,
                () -> service.login("nobody@carefirst.com", "x", "1.2.3.4"));

        assertEquals("Invalid email or password", e.getMessage());
        verify(auditDao).logAction(isNull(), eq("LOGIN_FAILED"), contains("nobody@carefirst.com"), eq("1.2.3.4"));
    }

    @Test
    @DisplayName("Blank email or password is rejected before touching the database")
    void blankCredentials() throws Exception {
        assertThrows(AuthenticationException.class, () -> service.login("", "x", "ip"));
        assertThrows(AuthenticationException.class, () -> service.login("a@b.com", "  ", "ip"));
        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("Locked account cannot log in until the lock expires, even with the right password")
    void lockedAccount() throws Exception {
        User locked = patient("LOCKED");
        locked.setLockedUntil(new Timestamp(System.currentTimeMillis() + 10 * 60_000));
        when(userDao.findByEmail(anyString())).thenReturn(Optional.of(locked));

        AuthenticationException e = assertThrows(AuthenticationException.class,
                () -> service.login("rahul@carefirst.com", "Patient@123", "ip"));

        assertTrue(e.getMessage().startsWith("Account is locked"));
    }

    @Test
    @DisplayName("Expired lock is cleared automatically and the user can log in")
    void expiredLockIsReset() throws Exception {
        User locked = patient("LOCKED");
        locked.setLockedUntil(new Timestamp(System.currentTimeMillis() - 60_000));
        when(userDao.findByEmail(anyString())).thenReturn(Optional.of(locked));

        User user = service.login("rahul@carefirst.com", "Patient@123", "ip");

        assertEquals("ACTIVE", user.getStatus());
    }

    @Test
    @DisplayName("Disabled (inactive) account is refused")
    void inactiveAccount() throws Exception {
        when(userDao.findByEmail(anyString())).thenReturn(Optional.of(patient("INACTIVE")));

        AuthenticationException e = assertThrows(AuthenticationException.class,
                () -> service.login("rahul@carefirst.com", "Patient@123", "ip"));

        assertTrue(e.getMessage().contains("disabled"));
    }
}
