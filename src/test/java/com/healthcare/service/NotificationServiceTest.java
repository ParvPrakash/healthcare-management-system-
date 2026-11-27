package com.healthcare.service;

import com.healthcare.dao.NotificationDao;
import com.healthcare.dao.UserDao;
import com.healthcare.model.Notification;
import com.healthcare.model.Patient;
import com.healthcare.notification.NotificationChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests that notifications are always stored in-app and copied to external channels safely.
 */
class NotificationServiceTest {
    private NotificationDao notificationDao;
    private UserDao userDao;
    private NotificationChannel email;
    private NotificationService service;

    @BeforeEach
    void setUp() throws Exception {
        notificationDao = mock(NotificationDao.class);
        userDao = mock(UserDao.class);
        email = mock(NotificationChannel.class);
        when(email.name()).thenReturn("email");
        Patient p = new Patient();
        p.setId(7);
        p.setEmail("rahul@carefirst.com");
        when(userDao.findById(7)).thenReturn(Optional.of(p));
        service = new NotificationService(notificationDao, userDao, List.of(email));
    }

    @Test
    @DisplayName("Every notification is saved in-app")
    void savesInApp() throws Exception {
        service.sendNotification(7, "Hello", "Body", "INFO");

        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(notificationDao).save(saved.capture());
        assertEquals(7, saved.getValue().getUserId());
        assertEquals("Hello", saved.getValue().getTitle());
    }

    @Test
    @DisplayName("Enabled channel receives the message at the user's email address")
    void deliversToChannel() throws Exception {
        int delivered = service.deliverNow(7, "Reminder", "See you at 11", List.of(email));

        assertEquals(1, delivered);
        verify(email).deliver("rahul@carefirst.com", "Reminder", "See you at 11");
    }

    @Test
    @DisplayName("A failing channel is logged and does not throw")
    void channelFailureIsContained() throws Exception {
        doThrow(new RuntimeException("SMTP down")).when(email).deliver(anyString(), anyString(), anyString());

        assertEquals(0, service.deliverNow(7, "Reminder", "Body", List.of(email)));
    }

    @Test
    @DisplayName("Disabled channels are skipped entirely")
    void disabledChannelSkipped() throws Exception {
        when(email.isEnabled()).thenReturn(false);

        service.dispatchExternal(7, "Reminder", "Body");

        verify(email, never()).deliver(anyString(), anyString(), anyString());
        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("Unknown user means nothing is sent")
    void unknownUser() throws Exception {
        when(userDao.findById(99)).thenReturn(Optional.empty());
        assertEquals(0, service.deliverNow(99, "t", "m", List.of(email)));
        verify(email, never()).deliver(anyString(), anyString(), anyString());
    }
}
