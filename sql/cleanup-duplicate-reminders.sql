-- One-time cleanup: the old reminder job saved a new "Appointment Reminder" every 15 minutes.
-- Keeps the earliest copy of each identical reminder (same user, message and day) and deletes the rest.
USE healthcare_db;

DELETE n FROM notifications n
JOIN notifications keep_row
  ON keep_row.user_id = n.user_id
 AND keep_row.title = n.title
 AND keep_row.message = n.message
 AND DATE(keep_row.created_at) = DATE(n.created_at)
 AND keep_row.id < n.id
WHERE n.title = 'Appointment Reminder';
