package com.healthcare.dao;

import com.healthcare.exception.DatabaseException;
import com.healthcare.model.Notification;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

/**
 * Data access contract for in-app notifications.
 */
public interface NotificationDao extends Repository<Notification, Integer> {
    List<Notification> findByUserId(int userId, int limit) throws DatabaseException;
    int countUnreadByUserId(int userId) throws DatabaseException;
    void markAllRead(int userId) throws DatabaseException;
    void markRead(int notificationId) throws DatabaseException;
    Notification saveTransactional(Connection conn, Notification notification) throws DatabaseException;

    /**
     * Checks whether this user already received a notification with the same title and
     * message on or after the given date. Used to send each reminder only once.
     */
    boolean existsForUserSince(int userId, String title, String message, LocalDate since) throws DatabaseException;
}
