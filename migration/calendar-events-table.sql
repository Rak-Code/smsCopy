-- Calendar Events Table Migration
-- This script creates the calendar_events table for the Calendar Management Module

CREATE TABLE IF NOT EXISTS calendar_events (
    event_id VARCHAR(32) NOT NULL PRIMARY KEY,
    school_id VARCHAR(32) NOT NULL,
    session_id VARCHAR(32) NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NULL,
    event_type ENUM('HOLIDAY', 'EVENT', 'MEETING') NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    start_time TIME NULL,
    end_time TIME NULL,
    is_all_day BOOLEAN DEFAULT TRUE,
    audience_type ENUM('SCHOOL_WIDE', 'CLASS_SPECIFIC', 'TEACHER_SPECIFIC', 'STUDENT_SPECIFIC') NOT NULL,
    target_class_id VARCHAR(32) NULL,
    target_teacher_id VARCHAR(32) NULL,
    target_student_id VARCHAR(32) NULL,
    location VARCHAR(255) NULL,
    organizer_name VARCHAR(255) NULL,
    organizer_contact VARCHAR(255) NULL,
    reminder_minutes INT NULL,
    recurrence_pattern VARCHAR(50) NULL,
    recurrence_end_date DATE NULL,
    status ENUM('ACTIVE', 'CANCELLED', 'COMPLETED') DEFAULT 'ACTIVE',
    created_by VARCHAR(32) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes for better performance
    INDEX idx_calendar_school (school_id),
    INDEX idx_calendar_session (session_id),
    INDEX idx_calendar_type (event_type),
    INDEX idx_calendar_audience (audience_type),
    INDEX idx_calendar_dates (start_date, end_date),
    INDEX idx_calendar_status (status),
    INDEX idx_calendar_created_by (created_by),
    INDEX idx_calendar_target_class (target_class_id),
    INDEX idx_calendar_target_teacher (target_teacher_id),
    INDEX idx_calendar_target_student (target_student_id),
    
    -- Foreign key constraints (commented out for now as referenced tables might not exist yet)
    -- FOREIGN KEY (school_id) REFERENCES schools(school_id) ON DELETE CASCADE,
    -- FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id) ON DELETE SET NULL,
    -- FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE RESTRICT,
    -- FOREIGN KEY (target_class_id) REFERENCES school_classes(class_id) ON DELETE SET NULL,
    -- FOREIGN KEY (target_teacher_id) REFERENCES users(user_id) ON DELETE SET NULL,
    -- FOREIGN KEY (target_student_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- Add comments to the table and columns
ALTER TABLE calendar_events COMMENT = 'Calendar events including holidays, events, and meetings';

ALTER TABLE calendar_events MODIFY COLUMN event_id VARCHAR(32) NOT NULL COMMENT 'Unique identifier for the calendar event';
ALTER TABLE calendar_events MODIFY COLUMN school_id VARCHAR(32) NOT NULL COMMENT 'Reference to the school this event belongs to';
ALTER TABLE calendar_events MODIFY COLUMN session_id VARCHAR(32) NULL COMMENT 'Reference to the academic session (optional)';
ALTER TABLE calendar_events MODIFY COLUMN title VARCHAR(255) NOT NULL COMMENT 'Title of the calendar event';
ALTER TABLE calendar_events MODIFY COLUMN description TEXT NULL COMMENT 'Detailed description of the event';
ALTER TABLE calendar_events MODIFY COLUMN event_type ENUM('HOLIDAY', 'EVENT', 'MEETING') NOT NULL COMMENT 'Type of calendar event';
ALTER TABLE calendar_events MODIFY COLUMN start_date DATE NOT NULL COMMENT 'Start date of the event';
ALTER TABLE calendar_events MODIFY COLUMN end_date DATE NULL COMMENT 'End date of the event (for multi-day events)';
ALTER TABLE calendar_events MODIFY COLUMN start_time TIME NULL COMMENT 'Start time of the event (for time-specific events)';
ALTER TABLE calendar_events MODIFY COLUMN end_time TIME NULL COMMENT 'End time of the event (for time-specific events)';
ALTER TABLE calendar_events MODIFY COLUMN is_all_day BOOLEAN DEFAULT TRUE COMMENT 'Whether the event is all-day or time-specific';
ALTER TABLE calendar_events MODIFY COLUMN audience_type ENUM('SCHOOL_WIDE', 'CLASS_SPECIFIC', 'TEACHER_SPECIFIC', 'STUDENT_SPECIFIC') NOT NULL COMMENT 'Target audience for the event';
ALTER TABLE calendar_events MODIFY COLUMN target_class_id VARCHAR(32) NULL COMMENT 'Target class ID for class-specific events';
ALTER TABLE calendar_events MODIFY COLUMN target_teacher_id VARCHAR(32) NULL COMMENT 'Target teacher ID for teacher-specific events';
ALTER TABLE calendar_events MODIFY COLUMN target_student_id VARCHAR(32) NULL COMMENT 'Target student ID for student-specific events';
ALTER TABLE calendar_events MODIFY COLUMN location VARCHAR(255) NULL COMMENT 'Location where the event takes place';
ALTER TABLE calendar_events MODIFY COLUMN organizer_name VARCHAR(255) NULL COMMENT 'Name of the event organizer';
ALTER TABLE calendar_events MODIFY COLUMN organizer_contact VARCHAR(255) NULL COMMENT 'Contact information of the organizer';
ALTER TABLE calendar_events MODIFY COLUMN reminder_minutes INT NULL COMMENT 'Reminder time in minutes before the event';
ALTER TABLE calendar_events MODIFY COLUMN recurrence_pattern VARCHAR(50) NULL COMMENT 'Recurrence pattern for recurring events';
ALTER TABLE calendar_events MODIFY COLUMN recurrence_end_date DATE NULL COMMENT 'End date for recurring events';
ALTER TABLE calendar_events MODIFY COLUMN status ENUM('ACTIVE', 'CANCELLED', 'COMPLETED') DEFAULT 'ACTIVE' COMMENT 'Current status of the event';
ALTER TABLE calendar_events MODIFY COLUMN created_by VARCHAR(32) NOT NULL COMMENT 'User ID who created the event';
ALTER TABLE calendar_events MODIFY COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Timestamp when the event was created';
ALTER TABLE calendar_events MODIFY COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Timestamp when the event was last updated';



-- Create a view for easier querying of active events
CREATE OR REPLACE VIEW active_calendar_events AS
SELECT 
    ce.*,
    CASE 
        WHEN ce.end_date IS NULL THEN ce.start_date
        ELSE ce.end_date
    END AS effective_end_date,
    CASE 
        WHEN ce.end_date IS NULL THEN FALSE
        ELSE TRUE
    END AS is_multi_day,
    CASE 
        WHEN ce.start_time IS NOT NULL AND ce.end_time IS NOT NULL THEN TRUE
        ELSE FALSE
    END AS is_time_specific,
    CASE 
        WHEN ce.recurrence_pattern IS NOT NULL AND ce.recurrence_pattern != '' THEN TRUE
        ELSE FALSE
    END AS is_recurring
FROM calendar_events ce
WHERE ce.status = 'ACTIVE';

-- Create a view for upcoming events (next 30 days)
CREATE OR REPLACE VIEW upcoming_calendar_events AS
SELECT 
    ce.*,
    DATEDIFF(ce.start_date, CURDATE()) AS days_until_event
FROM calendar_events ce
WHERE ce.status = 'ACTIVE'
  AND ce.start_date >= CURDATE()
  AND ce.start_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)
ORDER BY ce.start_date ASC, ce.start_time ASC;

-- Create a view for overdue events
CREATE OR REPLACE VIEW overdue_calendar_events AS
SELECT 
    ce.*,
    DATEDIFF(CURDATE(), COALESCE(ce.end_date, ce.start_date)) AS days_overdue
FROM calendar_events ce
WHERE ce.status = 'ACTIVE'
  AND (ce.end_date IS NULL AND ce.start_date < CURDATE())
  OR (ce.end_date IS NOT NULL AND ce.end_date < CURDATE())
ORDER BY ce.start_date DESC;
