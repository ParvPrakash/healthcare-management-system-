package com.healthcare.service;

import com.healthcare.concurrent.SlotLockManager;
import com.healthcare.dao.*;
import com.healthcare.exception.AccessDeniedException;
import com.healthcare.exception.AppointmentConflictException;
import com.healthcare.exception.ResourceNotFoundException;
import com.healthcare.exception.ValidationException;
import com.healthcare.model.Admin;
import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.model.User;
import com.healthcare.model.AppointmentStatus;
import com.healthcare.model.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the booking transaction: commit on success, rollback on every failure,
 * and the slot lock always being released.
 *
 * <p>A mock JDBC {@link Connection} is supplied directly so the unit tests verify
 * commit()/rollback() without initializing the HikariCP database pool.</p>
 */
class AppointmentServiceTest {
    private static final int DOCTOR = 2, PATIENT = 7, SLOT = 4_242;

    private AppointmentDao appointmentDao;
    private ScheduleDao scheduleDao;
    private NotificationDao notificationDao;
    private AuditDao auditDao;
    private Connection conn;
    private AppointmentService.ConnectionSupplier connectionSupplier;
    private AppointmentService service;

    @BeforeEach
    void setUp() throws Exception {
        appointmentDao = mock(AppointmentDao.class);
        scheduleDao = mock(ScheduleDao.class);
        notificationDao = mock(NotificationDao.class);
        auditDao = mock(AuditDao.class);
        conn = mock(Connection.class);
        connectionSupplier = mock(AppointmentService.ConnectionSupplier.class);
        when(connectionSupplier.get()).thenReturn(conn);
        service = new AppointmentService(appointmentDao, scheduleDao, notificationDao, auditDao, connectionSupplier);
    }

    private TimeSlot freeSlot(int doctorId) {
        return new TimeSlot(SLOT, doctorId, LocalDate.now().plusDays(1), LocalTime.of(10, 0), LocalTime.of(10, 30), false);
    }

    @Test
    @DisplayName("Successful booking marks the slot booked, saves the appointment and commits")
    void bookingCommits() throws Exception {
        when(scheduleDao.findSlotByIdForUpdate(conn, SLOT)).thenReturn(Optional.of(freeSlot(DOCTOR)));
        when(appointmentDao.saveTransactional(eq(conn), any())).thenAnswer(inv -> {
            Appointment a = inv.getArgument(1);
            a.setId(101);
            return a;
        });

        Appointment booked = service.bookAppointment(PATIENT, DOCTOR, SLOT, " Fever ", "ip");

        assertEquals(101, booked.getId());
        assertEquals(AppointmentStatus.CONFIRMED, booked.getStatus());
        assertEquals("Fever", booked.getReason());
        verify(scheduleDao).markSlotBooked(conn, SLOT, true);
        verify(notificationDao, times(2)).saveTransactional(eq(conn), any());
        verify(conn).commit();
        verify(conn, never()).rollback();
        assertLockReleased();
    }

    @Test
    @DisplayName("Slot that is already booked is refused and the transaction rolls back")
    void alreadyBookedSlotRollsBack() throws Exception {
        TimeSlot taken = freeSlot(DOCTOR);
        taken.setBooked(true);
        when(scheduleDao.findSlotByIdForUpdate(conn, SLOT)).thenReturn(Optional.of(taken));

        assertThrows(AppointmentConflictException.class,
                () -> service.bookAppointment(PATIENT, DOCTOR, SLOT, "Fever", "ip"));

        verify(conn).rollback();
        verify(conn, never()).commit();
        verify(appointmentDao, never()).saveTransactional(any(), any());
        assertLockReleased();
    }

    @Test
    @DisplayName("Slot belonging to a different doctor is rejected")
    void slotOfAnotherDoctor() throws Exception {
        when(scheduleDao.findSlotByIdForUpdate(conn, SLOT)).thenReturn(Optional.of(freeSlot(99)));

        assertThrows(ValidationException.class,
                () -> service.bookAppointment(PATIENT, DOCTOR, SLOT, "Fever", "ip"));
        verify(conn).rollback();
        assertLockReleased();
    }

    @Test
    @DisplayName("Missing slot gives a not-found error and rolls back")
    void missingSlot() throws Exception {
        when(scheduleDao.findSlotByIdForUpdate(conn, SLOT)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.bookAppointment(PATIENT, DOCTOR, SLOT, "Fever", "ip"));
        verify(conn).rollback();
        assertLockReleased();
    }

    @Test
    @DisplayName("Blank reason is rejected before any database work")
    void blankReason() {
        assertThrows(ValidationException.class,
                () -> service.bookAppointment(PATIENT, DOCTOR, SLOT, "   ", "ip"));
        verifyNoInteractions(connectionSupplier);
    }

    // ---- Reschedule, cancel, complete: resource ownership and closed appointments ----

    private static final int APPT = 55, OLD_SLOT = 4_241;

    private static <U extends User> U user(U u, int id) {
        u.setId(id);
        return u;
    }

    private Appointment appointment(AppointmentStatus status) throws Exception {
        Appointment a = new Appointment();
        a.setId(APPT);
        a.setPatientId(PATIENT);
        a.setDoctorId(DOCTOR);
        a.setSlotId(OLD_SLOT);
        a.setStatus(status);
        when(appointmentDao.findById(APPT)).thenReturn(Optional.of(a));
        return a;
    }

    @Test
    @DisplayName("Patient reschedules their own appointment: old slot freed, new slot booked, commit")
    void rescheduleOwnAppointment() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);
        when(scheduleDao.findSlotByIdForUpdate(conn, SLOT)).thenReturn(Optional.of(freeSlot(DOCTOR)));

        assertTrue(service.rescheduleAppointment(APPT, SLOT, user(new Patient(), PATIENT), "ip"));

        verify(scheduleDao).markSlotBooked(conn, OLD_SLOT, false);
        verify(scheduleDao).markSlotBooked(conn, SLOT, true);
        verify(appointmentDao).rescheduleTransactional(eq(conn), eq(APPT), eq(SLOT), any(), any(), any());
        verify(conn).commit();
        assertLockReleased();
    }

    @Test
    @DisplayName("Rescheduling into a slot that was just taken is a conflict and changes nothing")
    void rescheduleIntoTakenSlot() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);
        TimeSlot taken = freeSlot(DOCTOR);
        taken.setBooked(true);
        when(scheduleDao.findSlotByIdForUpdate(conn, SLOT)).thenReturn(Optional.of(taken));

        assertThrows(AppointmentConflictException.class,
                () -> service.rescheduleAppointment(APPT, SLOT, user(new Patient(), PATIENT), "ip"));
        verify(scheduleDao, never()).markSlotBooked(any(), anyInt(), anyBoolean());
        verify(conn).rollback();
        assertLockReleased();
    }

    @Test
    @DisplayName("Rescheduling into another doctor's slot is refused")
    void rescheduleToOtherDoctorsSlot() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);
        when(scheduleDao.findSlotByIdForUpdate(conn, SLOT)).thenReturn(Optional.of(freeSlot(99)));

        assertThrows(AppointmentConflictException.class,
                () -> service.rescheduleAppointment(APPT, SLOT, user(new Patient(), PATIENT), "ip"));
        verify(scheduleDao, never()).markSlotBooked(any(), anyInt(), anyBoolean());
        verify(conn).rollback();
    }

    @Test
    @DisplayName("Another patient can't reschedule someone else's appointment")
    void rescheduleSomeoneElses() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);

        assertThrows(AccessDeniedException.class,
                () -> service.rescheduleAppointment(APPT, SLOT, user(new Patient(), 999), "ip"));
        verify(scheduleDao, never()).markSlotBooked(any(), anyInt(), anyBoolean());
        verify(conn).rollback();
        assertLockReleased();
    }

    @Test
    @DisplayName("A cancelled appointment can't be rescheduled")
    void rescheduleCancelled() throws Exception {
        appointment(AppointmentStatus.CANCELLED);

        assertThrows(AppointmentConflictException.class,
                () -> service.rescheduleAppointment(APPT, SLOT, user(new Patient(), PATIENT), "ip"));
        verify(conn).rollback();
    }

    @Test
    @DisplayName("Patient cancels their own appointment: slot freed, both sides notified, commit")
    void cancelOwnAppointment() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);

        assertTrue(service.cancelAppointment(APPT, "Busy", user(new Patient(), PATIENT), "ip"));

        verify(scheduleDao).markSlotBooked(conn, OLD_SLOT, false);
        verify(appointmentDao).updateStatusTransactional(conn, APPT, AppointmentStatus.CANCELLED);
        verify(notificationDao, times(2)).saveTransactional(eq(conn), any());
        verify(conn).commit();
    }

    @Test
    @DisplayName("Admin may cancel any appointment")
    void adminCancels() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);
        assertTrue(service.cancelAppointment(APPT, "Clinic closed", user(new Admin(), 1), "ip"));
        verify(conn).commit();
    }

    @Test
    @DisplayName("A doctor can't cancel another doctor's appointment")
    void cancelOtherDoctorsAppointment() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);

        assertThrows(AccessDeniedException.class,
                () -> service.cancelAppointment(APPT, "x", user(new Doctor(), 99), "ip"));
        verify(scheduleDao, never()).markSlotBooked(any(), anyInt(), anyBoolean());
        verify(conn).rollback();
    }

    @Test
    @DisplayName("Cancelling twice is refused, so the slot isn't freed again")
    void cancelTwice() throws Exception {
        appointment(AppointmentStatus.CANCELLED);

        assertThrows(AppointmentConflictException.class,
                () -> service.cancelAppointment(APPT, "x", user(new Patient(), PATIENT), "ip"));
        verify(scheduleDao, never()).markSlotBooked(any(), anyInt(), anyBoolean());
    }

    @Test
    @DisplayName("The appointment's doctor completes it")
    void doctorCompletes() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);
        assertTrue(service.completeAppointment(APPT, user(new Doctor(), DOCTOR), "ip"));
        verify(appointmentDao).updateStatusTransactional(conn, APPT, AppointmentStatus.COMPLETED);
        verify(conn).commit();
    }

    @Test
    @DisplayName("Patient, admin and other doctors can't complete an appointment")
    void othersCantComplete() throws Exception {
        appointment(AppointmentStatus.CONFIRMED);
        for (User u : new User[]{user(new Patient(), PATIENT), user(new Admin(), 1), user(new Doctor(), 99)}) {
            assertThrows(AccessDeniedException.class, () -> service.completeAppointment(APPT, u, "ip"), u.getRole().name());
        }
        verify(appointmentDao, never()).updateStatusTransactional(any(), anyInt(), any());
    }

    /** After every outcome another thread must be able to lock the slot again. */
    private void assertLockReleased() throws Exception {
        boolean free = java.util.concurrent.Executors.newSingleThreadExecutor().submit(() -> {
            boolean ok = SlotLockManager.tryLock(SLOT, 50, TimeUnit.MILLISECONDS);
            SlotLockManager.unlock(SLOT);
            return ok;
        }).get();
        assertTrue(free, "slot lock must be released");
    }
}
