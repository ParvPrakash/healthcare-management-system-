package com.healthcare.service;

import com.healthcare.dao.AppointmentDao;
import com.healthcare.dao.AppointmentDaoImpl;
import com.healthcare.dao.AuditDao;
import com.healthcare.dao.AuditDaoImpl;
import com.healthcare.dao.MedicalRecordDao;
import com.healthcare.dao.MedicalRecordDaoImpl;
import com.healthcare.exception.AccessDeniedException;
import com.healthcare.exception.DatabaseException;
import com.healthcare.exception.ResourceNotFoundException;
import com.healthcare.exception.ValidationException;
import com.healthcare.model.Appointment;
import com.healthcare.model.MedicalRecord;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service managing Electronic Medical Records (EMR).
 */
public class RecordService {
    private static final Logger logger = LoggerFactory.getLogger(RecordService.class);

    private final MedicalRecordDao recordDao;
    private final AuditDao auditDao;
    private final AppointmentDao appointmentDao;

    public RecordService() {
        this(new MedicalRecordDaoImpl(), new AuditDaoImpl(), new AppointmentDaoImpl());
    }

    public RecordService(MedicalRecordDao recordDao, AuditDao auditDao, AppointmentDao appointmentDao) {
        this.recordDao = recordDao;
        this.auditDao = auditDao;
        this.appointmentDao = appointmentDao;
    }

    /**
     * Saves a record. Only a doctor may write one, only for a patient they treat, and only
     * over a record they wrote themselves.
     */
    public MedicalRecord createOrUpdateRecord(MedicalRecord record, User actor, String ipAddress)
            throws ValidationException, AccessDeniedException, ResourceNotFoundException, DatabaseException {
        if (actor == null || actor.getRole() != Role.DOCTOR) {
            throw new AccessDeniedException("Only doctors can write medical records");
        }
        Integer doctorId = actor.getId();
        record.setDoctorId(doctorId);

        if (record.getId() != null && record.getId() > 0) {
            MedicalRecord existing = recordDao.findById(record.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medical record not found"));
            if (!Objects.equals(existing.getDoctorId(), doctorId) || !Objects.equals(existing.getPatientId(), record.getPatientId())) {
                throw new AccessDeniedException("You can only edit records you wrote");
            }
        }
        if (record.getAppointmentId() != null && record.getAppointmentId() > 0) {
            Appointment app = appointmentDao.findById(record.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
            if (!Objects.equals(app.getDoctorId(), doctorId) || !Objects.equals(app.getPatientId(), record.getPatientId())) {
                throw new AccessDeniedException("That appointment isn't yours with this patient");
            }
        } else if (!treats(doctorId, record.getPatientId())) {
            throw new AccessDeniedException("You can only write records for your own patients");
        }

        if (record.getDiagnosis() == null || record.getDiagnosis().trim().isEmpty()) {
            throw new ValidationException("Diagnosis is required for clinical record");
        }
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }

        if (record.getId() != null && record.getId() > 0) {
            recordDao.update(record);
            auditDao.logAction(doctorId, "UPDATE_MEDICAL_RECORD", "Updated medical record #" + record.getId(), ipAddress);
            return record;
        } else {
            MedicalRecord saved = recordDao.save(record);
            auditDao.logAction(doctorId, "CREATE_MEDICAL_RECORD", "Created medical record for patient #" + record.getPatientId(), ipAddress);
            return saved;
        }
    }

    public List<MedicalRecord> getPatientHistory(int patientId) throws DatabaseException {
        return recordDao.findByPatientId(patientId);
    }

    /**
     * A patient's history as seen by a doctor: only a doctor who has (or had) an appointment
     * with that patient may read it.
     */
    public List<MedicalRecord> getPatientHistoryForDoctor(User doctor, int patientId)
            throws AccessDeniedException, DatabaseException {
        if (doctor == null || doctor.getRole() != Role.DOCTOR || !treats(doctor.getId(), patientId)) {
            throw new AccessDeniedException("You can only view records of your own patients");
        }
        return recordDao.findByPatientId(patientId);
    }

    /** True if this doctor has any appointment, past or upcoming, with this patient. */
    boolean treats(Integer doctorId, Integer patientId) throws DatabaseException {
        if (doctorId == null || patientId == null) return false;
        return appointmentDao.findByDoctorId(doctorId).stream()
                .anyMatch(a -> Objects.equals(a.getPatientId(), patientId));
    }

    public List<MedicalRecord> getDoctorRecords(int doctorId) throws DatabaseException {
        return recordDao.findByDoctorId(doctorId);
    }

    public Optional<MedicalRecord> getRecordById(int recordId) throws DatabaseException {
        return recordDao.findById(recordId);
    }

    public Optional<MedicalRecord> getRecordByAppointmentId(int appointmentId) throws DatabaseException {
        return recordDao.findByAppointmentId(appointmentId);
    }
}
