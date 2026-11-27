package com.healthcare.smoke;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MockitoSmokeTest {
    @Test
    void mockitoWorksOnThisJdk() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getServletPath()).thenReturn("/x");
        assertEquals("/x", req.getServletPath());
    }
}
