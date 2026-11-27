package com.healthcare.notification;

/**
 * A way of delivering a notification outside the app (for example email).
 *
 * <p>New channels (SMS, push) only need to implement this interface and be registered in
 * {@link com.healthcare.service.NotificationService}; no other code changes.</p>
 */
public interface NotificationChannel {

    /** Short name used in logs, e.g. "email". */
    String name();

    /** @return true only when the channel has the configuration it needs to send. */
    boolean isEnabled();

    /**
     * Delivers one message.
     *
     * @param recipient address for this channel (email address for the email channel)
     * @param subject   short title
     * @param body      message text
     * @throws Exception if delivery fails; callers log it and never fail the user's request
     */
    void deliver(String recipient, String subject, String body) throws Exception;
}
