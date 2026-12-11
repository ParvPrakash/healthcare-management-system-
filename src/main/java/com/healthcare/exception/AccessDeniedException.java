package com.healthcare.exception;

/**
 * Thrown when a signed-in user acts on an appointment or medical record that isn't theirs. (HTTP 403)
 */
public class AccessDeniedException extends HealthcareException {
    public AccessDeniedException(String message) {
        super(message, 403);
    }
}
