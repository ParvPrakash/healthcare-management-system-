package com.healthcare.service;

import com.healthcare.dao.AppointmentDao;
import com.healthcare.dao.AppointmentDaoImpl;
import com.healthcare.dao.NotificationDao;
import com.healthcare.dao.NotificationDaoImpl;
import com.healthcare.exception.DatabaseException;
import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Sends "appointment today" reminders to patients.
 *
 * <p>The background scheduler calls {@link #sendDueReminders(LocalDate)} every 15 minutes.
 * Each confirmed appointment gets exactly one reminder per day: before sending, we check
 * whether the same reminder was already stored for that patient today.</p>
 */
public class ReminderService {
    private static final Logger logger = LoggerFactory.getLogger(ReminderService.class);

    /** Title used for every reminder; also part of the duplicate check. */
    public static final String REMINDER_TITLE = "Appointment Reminder";

    private final AppointmentDao appointmentDao;
    private final NotificationDao notificationDao;
    private final NotificationService notificationService;

    public ReminderService() {
        this(new AppointmentDaoImpl(), new NotificationDaoImpl(), new NotificationService());
    }

    /** Constructor used by tests to inject fake DAOs. */
    public ReminderService(AppointmentDao appointmentDao, NotificationDao notificationDao,
                           NotificationService notificationService) {
        this.appointmentDao = appointmentDao;
        this.notificationDao = notificationDao;
        this.notificationService = notificationService;
    }

    /**
     * Builds the reminder text. The appointment reference makes the message unique per
     * appointment, so two appointments on the same day each get their own reminder.
     */
    public static String reminderMessage(Appointment a) {
        return "You have an appointment today at " + a.getFormattedTime()
                + " (Ref #" + a.getId() + ").";
    }

    /**
     * Sends reminders for today's confirmed appointments that have not been reminded yet.
     *
     * @param today the current date (passed in so tests can control it)
     * @return number of reminders actually sent
     */
    public int sendDueReminders(LocalDate today) throws DatabaseException {
        List<Appointment> todays = appointmentDao.findTodayAppointments();
        int sent = 0;
        for (Appointment a : todays) {
            if (a.getStatus() != AppointmentStatus.CONFIRMED) {
                continue;
            }
            String message = reminderMessage(a);
            boolean alreadySent = notificationDao.existsForUserSince(
                    a.getPatientId(), REMINDER_TITLE, message, today);
            if (alreadySent) {
                continue;
            }
            notificationService.sendNotification(a.getPatientId(), REMINDER_TITLE, message, "INFO");
            sent++;
        }
        if (sent > 0) {
            logger.info("Sent {} appointment reminder(s)", sent);
        }
        return sent;
    }
}
