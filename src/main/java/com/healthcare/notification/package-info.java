/**
 * Outbound notification channels (email today; SMS or push can be added later).
 *
 * <p>Every notification is always stored in-app first. Each {@link com.healthcare.notification.NotificationChannel}
 * then decides whether it is configured and delivers a copy outside the app.</p>
 */
package com.healthcare.notification;
