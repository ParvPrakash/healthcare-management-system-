package com.healthcare.service;

import com.healthcare.dao.AppointmentDao;
import com.healthcare.dao.NotificationDao;
import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Regression tests for the reminder job. The old job stored a new reminder every 15 minutes
 * (186 duplicates in the demo database); now each appointment gets one reminder per day.
 */
class ReminderServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    private AppointmentDao appointmentDao;
    private NotificationDao notificationDao;
    private NotificationService notificationService;
    private ReminderService reminders;

    @BeforeEach
    void setUp() {
        appointmentDao = mock(AppointmentDao.class);
        notificationDao = mock(NotificationDao.class);
        notificationService = mock(NotificationService.class);
        reminders = new ReminderService(appointmentDao, notificationDao, notificationService);
    }

    private Appointment appointment(int id, int patientId, AppointmentStatus status) {
        Appointment a = new Appointment();
        a.setId(id);
        a.setPatientId(patientId);
        a.setStatus(status);
        a.setAppointmentDate(TODAY);
        a.setStartTime(LocalTime.of(11, 0));
        a.setEndTime(LocalTime.of(11, 30));
        return a;
    }

    @Test
    @DisplayName("Confirmed appointment without a reminder today gets exactly one")
    void sendsReminderOnce() throws Exception {
        Appointment a = appointment(5, 7, AppointmentStatus.CONFIRMED);
        when(appointmentDao.findTodayAppointments()).thenReturn(List.of(a));
        when(notificationDao.existsForUserSince(anyInt(), anyString(), anyString(), any())).thenReturn(false);

        assertEquals(1, reminders.sendDueReminders(TODAY));

        verify(notificationService).sendNotification(7, ReminderService.REMINDER_TITLE,
                ReminderService.reminderMessage(a), "INFO");
    }

    @Test
    @DisplayName("Second sweep on the same day sends nothing (the bug that created duplicates)")
    void doesNotRepeatOnLaterSweeps() throws Exception {
        Appointment a = appointment(5, 7, AppointmentStatus.CONFIRMED);
        when(appointmentDao.findTodayAppointments()).thenReturn(List.of(a));
        when(notificationDao.existsForUserSince(eq(7), eq(ReminderService.REMINDER_TITLE),
                eq(ReminderService.reminderMessage(a)), eq(TODAY))).thenReturn(true);

        assertEquals(0, reminders.sendDueReminders(TODAY));
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("Cancelled and completed appointments are not reminded")
    void skipsNonConfirmed() throws Exception {
        when(appointmentDao.findTodayAppointments()).thenReturn(List.of(
                appointment(1, 7, AppointmentStatus.CANCELLED),
                appointment(2, 8, AppointmentStatus.COMPLETED)));

        assertEquals(0, reminders.sendDueReminders(TODAY));
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("Two appointments for the same patient get separate reminders")
    void messageIsUniquePerAppointment() {
        Appointment first = appointment(5, 7, AppointmentStatus.CONFIRMED);
        Appointment second = appointment(6, 7, AppointmentStatus.CONFIRMED);
        org.junit.jupiter.api.Assertions.assertNotEquals(
                ReminderService.reminderMessage(first), ReminderService.reminderMessage(second));
    }
}
