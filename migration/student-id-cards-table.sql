-- Student ID Cards Table Migration
-- This script creates the student_id_cards table for ID card management

USE school_management;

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

-- Add trigger for ID generation
DELIMITER $$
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
