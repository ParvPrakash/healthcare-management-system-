package com.healthcare.notification;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Map;
import java.util.Properties;

/**
 * Sends notifications by email over SMTP (Jakarta Mail).
 *
 * <p>Configured through environment variables so no password is ever committed:</p>
 * <ul>
 *   <li>{@code CAREFIRST_SMTP_HOST} (required to enable the channel)</li>
 *   <li>{@code CAREFIRST_SMTP_PORT} (default 587, STARTTLS)</li>
 *   <li>{@code CAREFIRST_SMTP_USER} / {@code CAREFIRST_SMTP_PASSWORD}</li>
 *   <li>{@code CAREFIRST_SMTP_FROM} (default: the SMTP user)</li>
 * </ul>
 * <p>If the host is not set, {@link #isEnabled()} returns false and nothing is sent.</p>
 */
public class EmailChannel implements NotificationChannel {
    private final String host;
    private final int port;
    private final String user;
    private final String password;
    private final String from;

    /** Reads configuration from the process environment. */
    public EmailChannel() {
        this(System.getenv());
    }

    /** Reads configuration from the given map (used by tests). */
    public EmailChannel(Map<String, String> env) {
        this.host = blankToNull(env.get("CAREFIRST_SMTP_HOST"));
        this.port = parsePort(env.get("CAREFIRST_SMTP_PORT"));
        this.user = blankToNull(env.get("CAREFIRST_SMTP_USER"));
        this.password = env.getOrDefault("CAREFIRST_SMTP_PASSWORD", "");
        String configuredFrom = blankToNull(env.get("CAREFIRST_SMTP_FROM"));
        this.from = configuredFrom != null ? configuredFrom : user;
    }

    @Override
    public String name() {
        return "email";
    }

    @Override
    public boolean isEnabled() {
        return host != null && from != null;
    }

    @Override
    public void deliver(String recipient, String subject, String body) throws Exception {
        if (!isEnabled()) {
            throw new IllegalStateException("Email channel is not configured");
        }
        Session session = Session.getInstance(smtpProperties(), user == null ? null : new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, password);
            }
        });
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from, "CareFirst Hospital"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
        message.setSubject("[CareFirst] " + subject, "UTF-8");
        message.setText(body + "\n\n— CareFirst Hospital & Clinics", "UTF-8");
        Transport.send(message);
    }

    /** SMTP settings for Jakarta Mail; package-private so tests can check them. */
    Properties smtpProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.auth", String.valueOf(user != null));
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        return props;
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static int parsePort(String s) {
        try {
            return (s == null || s.isBlank()) ? 587 : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 587;
        }
    }
}
