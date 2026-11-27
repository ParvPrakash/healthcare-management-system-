package com.healthcare.notification;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that the email channel stays off without SMTP settings and builds the right SMTP config.
 */
class EmailChannelTest {

    @Test
    @DisplayName("Without CAREFIRST_SMTP_HOST the channel is disabled and refuses to send")
    void disabledWithoutHost() {
        EmailChannel channel = new EmailChannel(Map.of());
        assertFalse(channel.isEnabled());
        assertThrows(IllegalStateException.class, () -> channel.deliver("a@b.com", "s", "b"));
    }

    @Test
    @DisplayName("With host and user configured the channel is enabled with STARTTLS on port 587")
    void enabledWithConfig() {
        EmailChannel channel = new EmailChannel(Map.of(
                "CAREFIRST_SMTP_HOST", "smtp.gmail.com",
                "CAREFIRST_SMTP_USER", "clinic@carefirst.com",
                "CAREFIRST_SMTP_PASSWORD", "app-password"));

        assertTrue(channel.isEnabled());
        Properties p = channel.smtpProperties();
        assertEquals("smtp.gmail.com", p.get("mail.smtp.host"));
        assertEquals("587", p.get("mail.smtp.port"));
        assertEquals("true", p.get("mail.smtp.auth"));
        assertEquals("true", p.get("mail.smtp.starttls.enable"));
    }

    @Test
    @DisplayName("Invalid port falls back to 587")
    void badPortFallsBack() {
        EmailChannel channel = new EmailChannel(Map.of(
                "CAREFIRST_SMTP_HOST", "localhost",
                "CAREFIRST_SMTP_FROM", "noreply@carefirst.com",
                "CAREFIRST_SMTP_PORT", "abc"));
        assertEquals("587", channel.smtpProperties().get("mail.smtp.port"));
        assertEquals("false", channel.smtpProperties().get("mail.smtp.auth"));
    }
}
