package com.healthcare.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

/**
 * Creates the video-consultation room link for an appointment.
 *
 * <p>We use Jitsi Meet (free, browser-based, no install). The room name is an HMAC of the
 * appointment ID with a server secret, so it cannot be guessed from the appointment number
 * and the doctor and patient always get the same link.</p>
 *
 * <p>Set {@code CAREFIRST_TELEHEALTH_SECRET} in production; a demo secret is used otherwise.</p>
 */
public final class TelehealthLinks {
    private static final String BASE_URL = "https://meet.jit.si/";
    private static final String DEFAULT_SECRET = "carefirst-demo-telehealth-secret";

    private TelehealthLinks() {}

    /** Room link for an appointment using the configured (or demo) secret. */
    public static String roomUrl(int appointmentId) {
        String secret = System.getenv("CAREFIRST_TELEHEALTH_SECRET");
        return roomUrl(appointmentId, secret == null || secret.isBlank() ? DEFAULT_SECRET : secret);
    }

    /** Room link for an appointment with an explicit secret (used by tests). */
    public static String roomUrl(int appointmentId, String secret) {
        return BASE_URL + "CareFirst-" + roomToken(appointmentId, secret);
    }

    /** First 16 hex characters of HMAC-SHA256(secret, "appointment:" + id). */
    static String roomToken(int appointmentId, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(("appointment:" + appointmentId).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).substring(0, 16);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 not available", e);
        }
    }
}
