-- Complete Student Management Module Migration Script - FIXED VERSION
-- Run this script to add all missing tables and updates for Student Management Module
-- This script should be executed after the main updated_school_management.sql
-- Fixed MySQL syntax compatibility issues

USE school_management;

-- =========================
-- STUDENT ID CARDS TABLE
-- =========================

-- Student ID Cards Table
CREATE TABLE IF NOT EXISTS student_id_cards (
    card_id VARCHAR(32) NOT NULL PRIMARY KEY,
    school_id VARCHAR(32) NOT NULL,
    student_id VARCHAR(32) NOT NULL,
    card_number VARCHAR(50) NOT NULL UNIQUE,
    issue_date DATE NOT NULL,
    expiry_date DATE NULL,
    status ENUM('ACTIVE', 'INACTIVE', 'EXPIRED', 'LOST', 'DAMAGED') NOT NULL DEFAULT 'ACTIVE',
    qr_code VARCHAR(500) NULL,
    barcode VARCHAR(500) NULL,
    card_template_url VARCHAR(500) NULL,
    generated_card_url VARCHAR(500) NULL,
    generated_by VARCHAR(32) NOT NULL,
    generated_at DATETIME NULL,
    notes TEXT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign key constraints
    CONSTRAINT fk_student_id_card_school
        FOREIGN KEY (school_id) REFERENCES schools(school_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_student_id_card_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_student_id_card_generated_by
        FOREIGN KEY (generated_by) REFERENCES staff(staff_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,

    -- Check constraints
    CONSTRAINT chk_card_dates CHECK (
        expiry_date IS NULL OR expiry_date > issue_date
    ),

    -- Indexes for better performance
    INDEX idx_student_id_card_school (school_id),
    INDEX idx_student_id_card_student (student_id),
    INDEX idx_student_id_card_status (status),
    INDEX idx_student_id_card_issue_date (issue_date),
    INDEX idx_student_id_card_generated_by (generated_by)
) ENGINE=InnoDB;

-- Add comments to the table and columns
ALTER TABLE student_id_cards COMMENT = 'Student ID cards for identification and access control';

-- =========================
-- ADD RFID CARD FIELDS TO STUDENTS TABLE
-- =========================

-- Check if RFID card columns exist before adding them
SET @column_exists = (SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'school_management' 
    AND TABLE_NAME = 'students' 
    AND COLUMN_NAME = 'rfid_card_number');

-- Add RFID card number column if it doesn't exist
SET @sql = IF(@column_exists = 0, 
    'ALTER TABLE students ADD COLUMN rfid_card_number VARCHAR(50) NULL', 
    'SELECT "Column rfid_card_number already exists" as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Check if RFID card assigned at column exists
SET @column_exists = (SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'school_management' 
    AND TABLE_NAME = 'students' 
    AND COLUMN_NAME = 'rfid_card_assigned_at');

-- Add RFID card assigned at column if it doesn't exist
SET @sql = IF(@column_exists = 0, 
    'ALTER TABLE students ADD COLUMN rfid_card_assigned_at DATETIME NULL', 
    'SELECT "Column rfid_card_assigned_at already exists" as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add index for RFID card number (check if exists first)
SET @index_exists = (SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' 
    AND TABLE_NAME = 'students' 
    AND INDEX_NAME = 'idx_students_rfid_card');

SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_students_rfid_card ON students(rfid_card_number)', 
    'SELECT "Index idx_students_rfid_card already exists" as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add unique constraint for RFID card number (check if exists first)
SET @constraint_exists = (SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS 
    WHERE TABLE_SCHEMA = 'school_management' 
    AND TABLE_NAME = 'students' 
    AND CONSTRAINT_NAME = 'uniq_students_rfid_card');

SET @sql = IF(@constraint_exists = 0, 
    'ALTER TABLE students ADD CONSTRAINT uniq_students_rfid_card UNIQUE (rfid_card_number)', 
    'SELECT "Constraint uniq_students_rfid_card already exists" as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =========================
-- TRIGGERS FOR STUDENT ID CARDS
-- =========================

DELIMITER $$

-- Drop trigger if exists and recreate
DROP TRIGGER IF EXISTS trg_student_id_cards_id$$

-- Student ID Cards trigger
CREATE TRIGGER trg_student_id_cards_id
    BEFORE INSERT ON student_id_cards
    FOR EACH ROW
BEGIN
    IF NEW.card_id IS NULL OR NEW.card_id = '' THEN
        SET NEW.card_id = generate_custom_id('STUDENT_ID_CARD', 'SIC', 4, NEW.school_id);
    END IF;
    IF NEW.generated_at IS NULL THEN
        SET NEW.generated_at = NOW();
    END IF;
END$$

DELIMITER ;

-- =========================
-- VIEWS FOR STUDENT MANAGEMENT
-- =========================

-- Create a view for active student ID cards
CREATE OR REPLACE VIEW active_student_id_cards AS
SELECT
    sic.*,
    s.first_name,
    s.last_name,
    s.student_code,
    s.admission_number,
    sch.name AS school_name,
    CASE
        WHEN sic.expiry_date IS NULL THEN 'NO_EXPIRY'
        WHEN sic.expiry_date > CURDATE() THEN 'VALID'
        ELSE 'EXPIRED'
    END AS validity_status,
    DATEDIFF(sic.expiry_date, CURDATE()) AS days_until_expiry
FROM student_id_cards sic
JOIN students s ON sic.student_id = s.student_id
JOIN schools sch ON sic.school_id = sch.school_id
WHERE sic.status = 'ACTIVE'
ORDER BY sic.issue_date DESC;

-- Enhanced student view with current enrollment
CREATE OR REPLACE VIEW v_students_with_enrollment AS
SELECT
    s.*,
    ce.enrollment_id,
    ce.class_id,
    ce.roll_number,
    ce.academic_year AS current_academic_year,
    ce.enrollment_date,
    ce.status AS enrollment_status,
    u.username,
    u.email,
    u.status AS user_status
FROM students s
LEFT JOIN users u ON s.user_id = u.user_id
LEFT JOIN (
    SELECT DISTINCT
        ce1.student_id,
        ce1.enrollment_id,
        ce1.class_id,
        ce1.roll_number,
        ce1.academic_year,
        ce1.enrollment_date,
        ce1.status
    FROM class_enrollments ce1
    WHERE ce1.status = 'ENROLLED'
    AND ce1.academic_year = (
        SELECT MAX(ce2.academic_year)
        FROM class_enrollments ce2
        WHERE ce2.student_id = ce1.student_id
        AND ce2.status = 'ENROLLED'
    )
) ce ON s.student_id = ce.student_id
WHERE s.status = 'ACTIVE';

-- Student attendance summary view
CREATE OR REPLACE VIEW v_student_attendance_summary AS
SELECT
    s.student_id,
    s.school_id,
    s.student_code,
    s.first_name,
    s.last_name,
    CONCAT(s.first_name, ' ', s.last_name) AS full_name,
    ce.class_id,
    ce.roll_number,
    ce.academic_year,
    COUNT(a.attendance_id) AS total_attendance_days,
    SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) AS present_days,
    SUM(CASE WHEN a.status = 'ABSENT' THEN 1 ELSE 0 END) AS absent_days,
    SUM(CASE WHEN a.status = 'LATE' THEN 1 ELSE 0 END) AS late_days,
    SUM(CASE WHEN a.status = 'HALF_DAY' THEN 1 ELSE 0 END) AS half_days,
    SUM(CASE WHEN a.status = 'EXCUSED' THEN 1 ELSE 0 END) AS excused_days,
    CASE 
        WHEN COUNT(a.attendance_id) > 0 THEN
            ROUND((SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) * 100.0) / COUNT(a.attendance_id), 2)
        ELSE 0
    END AS attendance_percentage
FROM students s
LEFT JOIN class_enrollments ce ON s.student_id = ce.student_id AND ce.status = 'ENROLLED'
LEFT JOIN attendance a ON s.student_id = a.student_id
WHERE s.status = 'ACTIVE'
GROUP BY s.student_id, s.school_id, s.student_code, s.first_name, s.last_name, ce.class_id, ce.roll_number, ce.academic_year;

-- =========================
-- STORED PROCEDURES FOR STUDENT MANAGEMENT
-- =========================

DELIMITER $$

-- Drop and recreate procedures to avoid conflicts
DROP PROCEDURE IF EXISTS sp_get_student_statistics$$

-- Procedure to get student statistics
CREATE PROCEDURE sp_get_student_statistics(
    IN p_school_id VARCHAR(32)
)
BEGIN
    SELECT
        COUNT(*) AS total_students,
        SUM(CASE WHEN gender = 'MALE' THEN 1 ELSE 0 END) AS male_students,
        SUM(CASE WHEN gender = 'FEMALE' THEN 1 ELSE 0 END) AS female_students,
        SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END) AS active_students,
        SUM(CASE WHEN status != 'ACTIVE' THEN 1 ELSE 0 END) AS inactive_students,
        SUM(CASE WHEN scholarship_percentage > 0 THEN 1 ELSE 0 END) AS students_with_scholarship,
        AVG(YEAR(CURDATE()) - YEAR(date_of_birth)) AS average_age,
        SUM(CASE WHEN rfid_card_number IS NOT NULL THEN 1 ELSE 0 END) AS students_with_rfid
    FROM students
    WHERE school_id = p_school_id;
END$$

DROP PROCEDURE IF EXISTS sp_calculate_student_attendance_percentage$$

-- Procedure to calculate attendance percentage for a student
CREATE PROCEDURE sp_calculate_student_attendance_percentage(
    IN p_student_id VARCHAR(32),
    IN p_school_id VARCHAR(32),
    IN p_start_date DATE,
    IN p_end_date DATE,
    OUT p_attendance_percentage DECIMAL(5,2),
    OUT p_total_days INT,
    OUT p_present_days INT
)
BEGIN
    SELECT
        COUNT(*) INTO p_total_days
    FROM attendance
    WHERE student_id = p_student_id
      AND school_id = p_school_id
      AND attendance_date BETWEEN p_start_date AND p_end_date;

    SELECT
        COUNT(*) INTO p_present_days
    FROM attendance
    WHERE student_id = p_student_id
      AND school_id = p_school_id
      AND attendance_date BETWEEN p_start_date AND p_end_date
      AND status IN ('PRESENT', 'LATE');

    IF p_total_days > 0 THEN
        SET p_attendance_percentage = ROUND((p_present_days * 100.0) / p_total_days, 2);
    ELSE
        SET p_attendance_percentage = 0;
    END IF;
END$$

DELIMITER ;

-- =========================
-- INITIAL DATA SETUP (OPTIONAL)
-- =========================

-- Insert default ID card templates (optional)
INSERT IGNORE INTO student_id_cards (card_id, school_id, student_id, card_number, issue_date, status, generated_by, notes)
SELECT 
    'TEMPLATE_001',
    'SCH001', 
    'STU0001',
    'TEMPLATE_CARD',
    CURDATE(),
    'INACTIVE',
    'ADM001',
    'Default template card - not for actual use'
WHERE NOT EXISTS (SELECT 1 FROM student_id_cards WHERE card_id = 'TEMPLATE_001');

-- =========================
-- PERFORMANCE OPTIMIZATIONS
-- =========================

-- Additional indexes for better query performance (with existence checks)

-- Index for students full name
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'students' AND INDEX_NAME = 'idx_students_full_name');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_students_full_name ON students(first_name, last_name)', 
    'SELECT "Index idx_students_full_name already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for students admission year
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'students' AND INDEX_NAME = 'idx_students_admission_year');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_students_admission_year ON students(academic_year_admitted)', 
    'SELECT "Index idx_students_admission_year already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for students guardian info
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'students' AND INDEX_NAME = 'idx_students_guardian_info');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_students_guardian_info ON students(guardian_name, guardian_phone)', 
    'SELECT "Index idx_students_guardian_info already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for students scholarship
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'students' AND INDEX_NAME = 'idx_students_scholarship');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_students_scholarship ON students(scholarship_percentage)', 
    'SELECT "Index idx_students_scholarship already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for students transportation
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'students' AND INDEX_NAME = 'idx_students_transportation');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_students_transportation ON students(transportation_mode)', 
    'SELECT "Index idx_students_transportation already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for class enrollments student year
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'class_enrollments' AND INDEX_NAME = 'idx_class_enrollments_student_year');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_class_enrollments_student_year ON class_enrollments(student_id, academic_year)', 
    'SELECT "Index idx_class_enrollments_student_year already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for class enrollments class year
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'class_enrollments' AND INDEX_NAME = 'idx_class_enrollments_class_year');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_class_enrollments_class_year ON class_enrollments(class_id, academic_year)', 
    'SELECT "Index idx_class_enrollments_class_year already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for attendance student date
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'attendance' AND INDEX_NAME = 'idx_attendance_student_date');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_attendance_student_date ON attendance(student_id, attendance_date)', 
    'SELECT "Index idx_attendance_student_date already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for attendance class date
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'attendance' AND INDEX_NAME = 'idx_attendance_class_date');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_attendance_class_date ON attendance(class_id, attendance_date)', 
    'SELECT "Index idx_attendance_class_date already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Index for attendance date status
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'school_management' AND TABLE_NAME = 'attendance' AND INDEX_NAME = 'idx_attendance_date_status');
SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_attendance_date_status ON attendance(attendance_date, status)', 
    'SELECT "Index idx_attendance_date_status already exists" as message');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- =========================
-- DATA INTEGRITY CHECKS
-- =========================

-- Add check constraints if they don't exist
-- Note: MySQL 8.0+ supports check constraints

-- Verify foreign key constraints are properly set
SELECT 
    CONSTRAINT_NAME, 
    TABLE_NAME, 
    COLUMN_NAME, 
    REFERENCED_TABLE_NAME, 
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
WHERE REFERENCED_TABLE_SCHEMA = 'school_management' 
  AND TABLE_NAME IN ('students', 'class_enrollments', 'attendance', 'student_id_cards')
ORDER BY TABLE_NAME, CONSTRAINT_NAME;

-- =========================
-- COMPLETION MESSAGE
-- =========================

SELECT 'Student Management Module migration completed successfully!' AS migration_status,
       NOW() AS completed_at;

-- Show table counts
SELECT 
    'students' AS table_name, COUNT(*) AS record_count FROM students
UNION ALL
SELECT 
    'class_enrollments' AS table_name, COUNT(*) AS record_count FROM class_enrollments
UNION ALL
SELECT 
    'attendance' AS table_name, COUNT(*) AS record_count FROM attendance
UNION ALL
SELECT 
    'student_id_cards' AS table_name, COUNT(*) AS record_count FROM student_id_cards;
