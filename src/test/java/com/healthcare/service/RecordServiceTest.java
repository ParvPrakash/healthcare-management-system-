package com.healthcare.service;

import com.healthcare.dao.AppointmentDao;
import com.healthcare.dao.AuditDao;
import com.healthcare.dao.MedicalRecordDao;
import com.healthcare.exception.AccessDeniedException;
import com.healthcare.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Medical-record permissions: only a treating doctor reads a patient's history or writes a
 * record, and only over records they wrote.
 */
class RecordServiceTest {
    private static final int DOCTOR = 2, OTHER_DOCTOR = 3, PATIENT = 7, STRANGER = 8, APPT = 55, REC = 9;

    private MedicalRecordDao recordDao;
    private AppointmentDao appointmentDao;
    private RecordService service;

    @BeforeEach
    void setUp() throws Exception {
        recordDao = mock(MedicalRecordDao.class);
        appointmentDao = mock(AppointmentDao.class);
        service = new RecordService(recordDao, mock(AuditDao.class), appointmentDao);

        Appointment visit = new Appointment();
        visit.setId(APPT);
        visit.setDoctorId(DOCTOR);
        visit.setPatientId(PATIENT);
        when(appointmentDao.findById(APPT)).thenReturn(Optional.of(visit));
        when(appointmentDao.findByDoctorId(DOCTOR)).thenReturn(List.of(visit));
        when(appointmentDao.findByDoctorId(OTHER_DOCTOR)).thenReturn(List.of());
        when(recordDao.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private static <U extends User> U user(U u, int id) {
        u.setId(id);
        return u;
    }

    private static MedicalRecord record(Integer id, Integer appointmentId, int patientId) {
        MedicalRecord r = new MedicalRecord();
        r.setId(id);
        r.setAppointmentId(appointmentId);
        r.setPatientId(patientId);
        r.setDiagnosis("Flu");
        return r;
    }

    @Test
    @DisplayName("Treating doctor writes a record for their appointment")
    void treatingDoctorWrites() throws Exception {
        MedicalRecord saved = service.createOrUpdateRecord(record(null, APPT, PATIENT), user(new Doctor(), DOCTOR), "ip");
        assertEquals(DOCTOR, saved.getDoctorId());
        verify(recordDao).save(any());
    }

    @Test
    @DisplayName("Patients and admins can't write medical records")
    void nonDoctorsCantWrite() {
        for (User u : new User[]{user(new Patient(), PATIENT), user(new Admin(), 1)}) {
            assertThrows(AccessDeniedException.class,
                    () -> service.createOrUpdateRecord(record(null, APPT, PATIENT), u, "ip"), u.getRole().name());
        }
        verifyNoInteractions(recordDao);
    }

    @Test
    @DisplayName("A doctor can't write a record on another doctor's appointment")
    void otherDoctorsAppointment() {
        assertThrows(AccessDeniedException.class,
                () -> service.createOrUpdateRecord(record(null, APPT, PATIENT), user(new Doctor(), OTHER_DOCTOR), "ip"));
        verifyNoInteractions(recordDao);
    }

    @Test
    @DisplayName("Appointment and patient must match: no attaching a record to a different patient")
    void appointmentOfAnotherPatient() {
        assertThrows(AccessDeniedException.class,
                () -> service.createOrUpdateRecord(record(null, APPT, STRANGER), user(new Doctor(), DOCTOR), "ip"));
    }

    @Test
    @DisplayName("Without an appointment, a doctor may only write for a patient they treat")
    void noAppointmentStrangerPatient() throws Exception {
        assertThrows(AccessDeniedException.class,
                () -> service.createOrUpdateRecord(record(null, null, STRANGER), user(new Doctor(), DOCTOR), "ip"));
        assertNotNull(service.createOrUpdateRecord(record(null, null, PATIENT), user(new Doctor(), DOCTOR), "ip"));
    }

    @Test
    @DisplayName("A doctor can't overwrite a record written by another doctor")
    void editOthersRecord() throws Exception {
        MedicalRecord theirs = record(REC, null, PATIENT);
        theirs.setDoctorId(OTHER_DOCTOR);
        when(recordDao.findById(REC)).thenReturn(Optional.of(theirs));

        assertThrows(AccessDeniedException.class,
                () -> service.createOrUpdateRecord(record(REC, null, PATIENT), user(new Doctor(), DOCTOR), "ip"));
        verify(recordDao, never()).update(any());
    }

    @Test
    @DisplayName("Patient history is shown only to a doctor who treats that patient")
    void historyOnlyForTreatingDoctor() throws Exception {
        assertNotNull(service.getPatientHistoryForDoctor(user(new Doctor(), DOCTOR), PATIENT));
        assertThrows(AccessDeniedException.class, () -> service.getPatientHistoryForDoctor(user(new Doctor(), OTHER_DOCTOR), PATIENT));
        assertThrows(AccessDeniedException.class, () -> service.getPatientHistoryForDoctor(user(new Patient(), STRANGER), PATIENT));
    }
}
