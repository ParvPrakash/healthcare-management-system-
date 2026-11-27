package com.healthcare.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the security helpers: BCrypt passwords, CSRF tokens and registration rate limiting.
 */
class SecurityUtilsTest {

    @Nested
    @DisplayName("PasswordUtil (BCrypt)")
    class Passwords {
        @Test
        @DisplayName("Correct password matches, wrong one does not")
        void hashAndCheck() {
            String hash = PasswordUtil.hashPassword("Admin@123");
            assertTrue(hash.startsWith("$2a$10$"));
            assertTrue(PasswordUtil.checkPassword("Admin@123", hash));
            assertFalse(PasswordUtil.checkPassword("admin@123", hash));
        }

        @Test
        @DisplayName("Same password gives a different hash each time (random salt)")
        void saltedHashes() {
            assertNotEquals(PasswordUtil.hashPassword("Same@123"), PasswordUtil.hashPassword("Same@123"));
        }

        @Test
        @DisplayName("Blank passwords and broken hashes are handled safely")
        void edgeCases() {
            assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(""));
            assertFalse(PasswordUtil.checkPassword(null, "x"));
            assertFalse(PasswordUtil.checkPassword("x", "not-a-bcrypt-hash"));
        }
    }

    @Nested
    @DisplayName("CsrfUtil")
    class Csrf {
        private HttpSession session;
        private HttpServletRequest req;

        @BeforeEach
        void setUp() {
            Map<String, Object> attrs = new HashMap<>();
            session = mock(HttpSession.class);
            doAnswer(inv -> attrs.put(inv.getArgument(0), inv.getArgument(1)))
                    .when(session).setAttribute(anyString(), any());
            when(session.getAttribute(anyString())).thenAnswer(inv -> attrs.get(inv.<String>getArgument(0)));
            req = mock(HttpServletRequest.class);
            when(req.getSession(false)).thenReturn(session);
        }

        @Test
        @DisplayName("Token is created once per session and reused")
        void tokenIsStable() {
            String t1 = CsrfUtil.getOrCreateToken(session);
            assertTrue(t1.length() >= 40);
            assertEquals(t1, CsrfUtil.getOrCreateToken(session));
        }

        @Test
        @DisplayName("Form field or X-CSRF-TOKEN header with the right token is accepted")
        void validToken() {
            String token = CsrfUtil.getOrCreateToken(session);
            when(req.getParameter(CsrfUtil.CSRF_PARAM_NAME)).thenReturn(token);
            assertTrue(CsrfUtil.isValidToken(req));

            when(req.getParameter(CsrfUtil.CSRF_PARAM_NAME)).thenReturn(null);
            when(req.getHeader(CsrfUtil.CSRF_HEADER_NAME)).thenReturn(token);
            assertTrue(CsrfUtil.isValidToken(req));
        }

        @Test
        @DisplayName("Missing or forged token is rejected")
        void invalidToken() {
            CsrfUtil.getOrCreateToken(session);
            assertFalse(CsrfUtil.isValidToken(req));
            when(req.getParameter(CsrfUtil.CSRF_PARAM_NAME)).thenReturn("forged");
            assertFalse(CsrfUtil.isValidToken(req));
        }
    }

    @Nested
    @DisplayName("RegistrationRateLimiter")
    class RateLimit {
        @Test
        @DisplayName("Allows 5 registrations per IP per hour, then blocks; other IPs unaffected")
        void limitsPerIp() {
            RegistrationRateLimiter.reset();
            for (int i = 0; i < 5; i++) {
                assertTrue(RegistrationRateLimiter.tryAcquire("10.0.0.1"));
            }
            assertFalse(RegistrationRateLimiter.tryAcquire("10.0.0.1"));
            assertTrue(RegistrationRateLimiter.tryAcquire("10.0.0.2"));
            RegistrationRateLimiter.reset();
        }
    }
}
