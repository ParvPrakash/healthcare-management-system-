package com.healthcare.service;

import com.healthcare.concurrent.AsyncNotificationManager;
import com.healthcare.dao.NotificationDao;
import com.healthcare.dao.NotificationDaoImpl;
import com.healthcare.dao.UserDao;
import com.healthcare.dao.UserDaoImpl;
import com.healthcare.exception.DatabaseException;
import com.healthcare.model.Notification;
import com.healthcare.model.User;
import com.healthcare.notification.EmailChannel;
import com.healthcare.notification.NotificationChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Service managing user notifications.
 *
 * <p>Every notification is first stored in the database (shown in the app's bell menu).
 * A copy is then sent in the background through each configured {@link NotificationChannel}
 * (currently email). A failing channel is logged and never breaks the user's request.</p>
 */
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationDao notificationDao;
    private final UserDao userDao;
    private final List<NotificationChannel> channels;

    public NotificationService() {
        this(new NotificationDaoImpl(), new UserDaoImpl(), List.of(new EmailChannel()));
    }

    public NotificationService(NotificationDao notificationDao) {
        this(notificationDao, new UserDaoImpl(), List.of(new EmailChannel()));
    }

    /** Full constructor used by tests to inject fakes. */
    public NotificationService(NotificationDao notificationDao, UserDao userDao, List<NotificationChannel> channels) {
        this.notificationDao = notificationDao;
        this.userDao = userDao;
        this.channels = channels;
    }

    public List<Notification> getUserNotifications(int userId, int limit) throws DatabaseException {
        return notificationDao.findByUserId(userId, limit);
    }

    public int getUnreadCount(int userId) throws DatabaseException {
        return notificationDao.countUnreadByUserId(userId);
    }

    public void markAllAsRead(int userId) throws DatabaseException {
        notificationDao.markAllRead(userId);
    }

    public void markAsRead(int notificationId) throws DatabaseException {
        notificationDao.markRead(notificationId);
    }

    /**
     * Stores an in-app notification, then sends it through external channels in the background.
     */
    public void sendNotification(int userId, String title, String message, String type) throws DatabaseException {
        notificationDao.save(new Notification(userId, title, message, type));
        dispatchExternal(userId, title, message);
    }

    /**
     * Sends a copy of an (already stored) notification through every enabled channel.
     * Runs on the background notification thread pool so the web request returns immediately.
     */
    public void dispatchExternal(int userId, String title, String message) {
        List<NotificationChannel> enabled = channels.stream().filter(NotificationChannel::isEnabled).toList();
        if (enabled.isEmpty()) {
            return;
        }
        AsyncNotificationManager.submit(() -> deliverNow(userId, title, message, enabled));
    }

    /**
     * Delivers synchronously to the given channels. Package-private so tests can call it directly.
     *
     * @return number of channels that delivered successfully
     */
    int deliverNow(int userId, String title, String message, List<NotificationChannel> targets) {
        Optional<User> user;
        try {
            user = userDao.findById(userId);
        } catch (DatabaseException e) {
            logger.warn("Could not look up user #{} for notification delivery", userId, e);
            return 0;
        }
        if (user.isEmpty() || user.get().getEmail() == null) {
            return 0;
        }
        int delivered = 0;
        for (NotificationChannel channel : targets) {
            try {
                channel.deliver(user.get().getEmail(), title, message);
                delivered++;
                logger.info("Delivered '{}' to user #{} via {}", title, userId, channel.name());
            } catch (Exception e) {
                logger.warn("Channel {} failed for user #{}: {}", channel.name(), userId, e.getMessage());
            }
        }
        return delivered;
    }
}
