-- For databases created before Dec 2026: a cancelled appointment kept its slot locked
-- forever (UNIQUE slot_id), so a freed slot could never be booked again.
-- Run once as an administrator: mysql -u root -p healthcare_db < sql/migrate-rebook-cancelled-slots.sql
ALTER TABLE appointments
    ADD COLUMN active_slot_id INT AS (IF(status = 'CANCELLED', NULL, slot_id)) STORED,
    ADD UNIQUE KEY uq_active_appointment_slot (active_slot_id),
    ADD INDEX idx_app_slot (slot_id),
    DROP INDEX uq_appointment_slot;
