package com.healthcare.filter;

import com.healthcare.model.Admin;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.mockito.Mockito.*;

/**
 * Tests role-based access control: each role may only open its own area of the site.
 */
class RoleFilterTest {
    private final RoleFilter filter = new RoleFilter();
    private HttpServletRequest req;
    private HttpServletResponse res;
    private FilterChain chain;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        req = mock(HttpServletRequest.class);
        res = mock(HttpServletResponse.class);
        chain = mock(FilterChain.class);
        session = mock(HttpSession.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getSession(false)).thenReturn(session);
    }

    static Stream<Arguments> allowed() {
        return Stream.of(
                Arguments.of(new Admin(), "/admin/users"),
                Arguments.of(new Admin(), "/admin/db-test"),
                Arguments.of(new Doctor(), "/doctor/schedule"),
                Arguments.of(new Patient(), "/patient/booking"));
    }

    static Stream<Arguments> denied() {
        return Stream.of(
                Arguments.of(new Patient(), "/admin/users", "/patient/dashboard"),
                Arguments.of(new Patient(), "/admin/db-test", "/patient/dashboard"),
                Arguments.of(new Doctor(), "/admin/db-test", "/doctor/dashboard"),
                Arguments.of(new Patient(), "/doctor/records", "/patient/dashboard"),
                Arguments.of(new Doctor(), "/admin/audit", "/doctor/dashboard"),
                Arguments.of(new Admin(), "/patient/booking", "/admin/dashboard"));
    }

    @ParameterizedTest(name = "{0} may open {1}")
    @MethodSource("allowed")
    @DisplayName("Users reach pages that belong to their role")
    void allowsOwnArea(User user, String path) throws Exception {
        when(session.getAttribute("USER")).thenReturn(user);
        when(req.getRequestURI()).thenReturn(path);

        filter.doFilter(req, res, chain);

        verify(chain).doFilter(req, res);
        verify(res, never()).sendRedirect(anyString());
    }

    @ParameterizedTest(name = "{0} blocked from {1}")
    @MethodSource("denied")
    @DisplayName("Users are sent back to their own dashboard when opening another role's page")
    void blocksOtherAreas(User user, String path, String dashboard) throws Exception {
        when(session.getAttribute("USER")).thenReturn(user);
        when(req.getRequestURI()).thenReturn(path);

        filter.doFilter(req, res, chain);

        verify(res).sendRedirect(dashboard + "?error=access_denied");
        verify(chain, never()).doFilter(any(), any());
    }
}
