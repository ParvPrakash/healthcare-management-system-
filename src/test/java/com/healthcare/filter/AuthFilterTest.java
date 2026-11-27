package com.healthcare.filter;

import com.healthcare.model.Patient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

/**
 * Tests the authentication guard that protects /admin, /doctor, /patient and /profile routes.
 */
class AuthFilterTest {
    private final AuthFilter filter = new AuthFilter();
    private HttpServletRequest req;
    private HttpServletResponse res;
    private FilterChain chain;

    @BeforeEach
    void setUp() {
        req = mock(HttpServletRequest.class);
        res = mock(HttpServletResponse.class);
        chain = mock(FilterChain.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test
    @DisplayName("Visitor without a session is redirected to /login with a return URL")
    void redirectsAnonymousUserToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getRequestURI()).thenReturn("/patient/appointments");
        when(req.getQueryString()).thenReturn("status=CONFIRMED");

        filter.doFilter(req, res, chain);

        verify(res).sendRedirect("/login?returnUrl=%2Fpatient%2Fappointments%3Fstatus%3DCONFIRMED");
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    @DisplayName("Session without a logged-in user is also redirected")
    void redirectsWhenSessionHasNoUser() throws Exception {
        HttpSession session = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("USER")).thenReturn(null);
        when(req.getRequestURI()).thenReturn("/admin/dashboard");

        filter.doFilter(req, res, chain);

        verify(res).sendRedirect("/login?returnUrl=%2Fadmin%2Fdashboard");
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    @DisplayName("Logged-in user passes through to the servlet")
    void letsAuthenticatedUserThrough() throws Exception {
        HttpSession session = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("USER")).thenReturn(new Patient());

        filter.doFilter(req, res, chain);

        verify(chain).doFilter(req, res);
        verify(res, never()).sendRedirect(anyString());
    }
}
