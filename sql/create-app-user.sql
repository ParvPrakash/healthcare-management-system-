-- ========================================================
-- Application-specific MySQL account for CareFirst.
-- Run ONCE as an administrator, then the app never uses root:
--   mysql -u root -p --init-command="SET @pw='choose-a-strong-password'" < sql/create-app-user.sql
-- and start the app with DB_USERNAME=carefirst_app DB_PASSWORD=<same password>.
-- ========================================================

CREATE DATABASE IF NOT EXISTS healthcare_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- NULLIF: a missing or empty @pw becomes "IDENTIFIED BY NULL", a syntax error that stops the script.
SET @create_user = CONCAT('CREATE USER IF NOT EXISTS ''carefirst_app''@''localhost'' IDENTIFIED BY ', QUOTE(NULLIF(@pw, '')));
-- Re-running with a new @pw changes the password.
SET @set_pw = CONCAT('ALTER USER ''carefirst_app''@''localhost'' IDENTIFIED BY ', QUOTE(NULLIF(@pw, '')));
PREPARE stmt FROM @create_user; EXECUTE stmt; DEALLOCATE PREPARE stmt;
PREPARE stmt FROM @set_pw; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Only this one database, only the rows: no other schemas, no users, no server admin.
GRANT SELECT, INSERT, UPDATE, DELETE ON healthcare_db.* TO 'carefirst_app'@'localhost';

-- Table changes: needed only for the first-run schema setup and the admin "Reset demo data" button.
-- In production, run sql/schema.sql as an administrator instead and leave this line out.
GRANT CREATE, DROP, ALTER, INDEX, REFERENCES ON healthcare_db.* TO 'carefirst_app'@'localhost';

FLUSH PRIVILEGES;
