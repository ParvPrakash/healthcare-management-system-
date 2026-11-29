package com.healthcare.service;

import com.healthcare.concurrent.SlotLockManager;
import com.healthcare.dao.*;
import com.healthcare.exception.AppointmentConflictException;
import com.healthcare.exception.ResourceNotFoundException;
import com.healthcare.exception.ValidationException;
import com.healthcare.model.Appointment;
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
