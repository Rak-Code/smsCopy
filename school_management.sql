-- Enhanced School Management System Database
-- MySQL 8.0 with improved design, custom ID generation, and performance optimizations
-- Fixed version: Merged redundant tables (academic_years into academic_sessions, classes/school_classes into classes with session_id,
-- subjects/class_subjects into subjects with session_id). Deprecated embedded section in classes, using class_sections instead.
-- Removed restrictive UNIQUE on platform_admins.role to allow multiple admins per role.
-- Uncommented FKs in calendar_events and added missing FKs where possible (assumed no bus_routes table, left as is).
-- Added CHECK for session date overlaps via trigger.
-- Consolidated views (kept latest v_class_summary, renamed others if conflicting).
-- Added missing junction for parents (student_parents).
-- Ensured consistent scoping with school_id and session_id.
-- Improved concurrency in sp_enroll_student with FOR UPDATE.
-- Added soft delete fields where useful (deleted_at).
-- Normalized guardian/emergency contacts into a contacts table.

DROP DATABASE IF EXISTS school_management;
CREATE DATABASE school_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE school_management;

-- =========================
-- ENHANCED ID GENERATION INFRASTRUCTURE
-- =========================
CREATE TABLE id_counters (
                             counter_key VARCHAR(64) NOT NULL,
                             counter_value BIGINT UNSIGNED NOT NULL DEFAULT 0,
                             school_id VARCHAR(36) NULL, -- For school-specific counters
                             created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                             updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             PRIMARY KEY (counter_key),
                             INDEX idx_counters_school (school_id)
) ENGINE=InnoDB;

-- Enhanced ID generation function with proper parameter syntax
DELIMITER $$
CREATE FUNCTION generate_custom_id(
    counter_key_param VARCHAR(64),
    prefix_param VARCHAR(10),
    pad_length_param INT,
    school_id_param VARCHAR(36)
)
    RETURNS VARCHAR(32)
    DETERMINISTIC
    READS SQL DATA
    MODIFIES SQL DATA
    SQL SECURITY DEFINER
BEGIN
    DECLARE next_value BIGINT UNSIGNED;
    DECLARE full_counter_key VARCHAR(128);

    -- Create school-specific counter key if school_id provided
    IF school_id_param IS NOT NULL THEN
        SET full_counter_key = CONCAT(counter_key_param, ':', school_id_param);
ELSE
        SET full_counter_key = counter_key_param;
END IF;

    -- Update counter atomically
INSERT INTO id_counters (counter_key, counter_value, school_id)
VALUES (full_counter_key, 1, school_id_param)
    ON DUPLICATE KEY UPDATE counter_value = counter_value + 1;

-- Get the new value
SELECT counter_value INTO next_value
FROM id_counters
WHERE counter_key = full_counter_key;

-- Return formatted ID
RETURN CONCAT(prefix_param, LPAD(next_value, pad_length_param, '0'));
END$$

-- Overloaded function for non-school specific IDs
CREATE FUNCTION generate_custom_id_simple(
    counter_key_param VARCHAR(64),
    prefix_param VARCHAR(10),
    pad_length_param INT
)
    RETURNS VARCHAR(32)
    DETERMINISTIC
    READS SQL DATA
    MODIFIES SQL DATA
    SQL SECURITY DEFINER
BEGIN
RETURN generate_custom_id(counter_key_param, prefix_param, pad_length_param, NULL);
END$$
DELIMITER ;

-- =========================
-- CORE TABLES WITH ENHANCED DESIGN
-- =========================

-- Platform Admins (Enhanced with better security fields, removed UNIQUE on role to allow multiples)
CREATE TABLE platform_admins (
                                 admin_id VARCHAR(32) PRIMARY KEY,
                                 username VARCHAR(100) NOT NULL UNIQUE,
                                 email VARCHAR(255) NOT NULL UNIQUE,
                                 password_hash VARCHAR(255) NOT NULL,
                                 salt VARCHAR(128) NOT NULL, -- Added for better password security
                                 first_name VARCHAR(100) NOT NULL,
                                 last_name VARCHAR(100) NOT NULL,
                                 role ENUM('SUPER_ADMIN', 'PLATFORM_ADMIN') NOT NULL DEFAULT 'PLATFORM_ADMIN',
                                 permissions JSON,
                                 status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
                                 failed_login_attempts TINYINT UNSIGNED DEFAULT 0,
                                 last_failed_login DATETIME NULL,
                                 last_login DATETIME NULL,
                                 password_changed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                 created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                 updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                 deleted_at DATETIME NULL, -- Soft delete

    -- Enhanced constraints
                                 CONSTRAINT chk_admin_email_format CHECK (email REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$'),
    CONSTRAINT chk_admin_username_length CHECK (CHAR_LENGTH(username) >= 3),
    CONSTRAINT chk_admin_failed_attempts CHECK (failed_login_attempts <= 10),

    INDEX idx_admin_status (status),
    INDEX idx_admin_last_login (last_login)
) ENGINE=InnoDB;

-- Subscription Plans (Enhanced with better pricing structure)
CREATE TABLE subscription_plans (
                                    plan_id VARCHAR(32) PRIMARY KEY,
                                    plan_name VARCHAR(100) NOT NULL,
                                    description TEXT,
                                    max_students INT UNSIGNED NOT NULL DEFAULT 0,
                                    max_staff INT UNSIGNED NOT NULL DEFAULT 0,
                                    features JSON,
                                    price_monthly DECIMAL(10, 2) UNSIGNED,
                                    price_yearly DECIMAL(10, 2) UNSIGNED,
                                    currency_code CHAR(3) DEFAULT 'USD',
                                    is_active BOOLEAN DEFAULT TRUE,
                                    sort_order TINYINT UNSIGNED DEFAULT 0,
                                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                    deleted_at DATETIME NULL,

                                    CONSTRAINT chk_plan_pricing CHECK (
                                        (price_monthly IS NULL AND price_yearly IS NULL) OR
                                        (price_monthly > 0 OR price_yearly > 0)
                                        ),
                                    CONSTRAINT chk_plan_limits CHECK (max_students >= 0 AND max_staff >= 0),

                                    INDEX idx_plan_active_sort (is_active, sort_order)
) ENGINE=InnoDB;

-- Schools (Enhanced with better address structure and validation)
CREATE TABLE schools (
                         school_id VARCHAR(32) PRIMARY KEY,
                         school_code VARCHAR(20) NOT NULL UNIQUE,
                         name VARCHAR(255) NOT NULL,
                         short_name VARCHAR(50),
                         address_line1 VARCHAR(255),
                         address_line2 VARCHAR(255),
                         city VARCHAR(100),
                         state VARCHAR(100),
                         country CHAR(2) NOT NULL DEFAULT 'US', -- ISO country code
                         postal_code VARCHAR(20),
                         contact_email VARCHAR(255),
                         contact_phone VARCHAR(20),
                         alternate_phone VARCHAR(20),
                         logo_url VARCHAR(500),
                         website_url VARCHAR(500),
                         established_year YEAR,
                         school_type ENUM('PUBLIC', 'PRIVATE', 'INTERNATIONAL', 'CHARTER') NOT NULL,
                         registration_number VARCHAR(100),
                         tax_id VARCHAR(50),
                         onboarding_completed BOOLEAN DEFAULT FALSE,
                         status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
                         timezone VARCHAR(50) DEFAULT 'UTC',
                         academic_year_start_month TINYINT UNSIGNED DEFAULT 8, -- August
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                         updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         deleted_at DATETIME NULL,

                         CONSTRAINT chk_school_email_format CHECK (
                             contact_email IS NULL OR
                             contact_email REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$'
),
    CONSTRAINT chk_school_established_year CHECK (
        established_year IS NULL OR
        established_year BETWEEN 1800 AND 2100
    ),
    CONSTRAINT chk_school_academic_month CHECK (
        academic_year_start_month BETWEEN 1 AND 12
    ),

    INDEX idx_school_status_type (status, school_type),
    INDEX idx_school_country_state (country, state),
    FULLTEXT idx_school_search (name, short_name, city)
) ENGINE=InnoDB;

ALTER TABLE schools ADD COLUMN address VARCHAR(255) NULL;

-- Enhanced Users table with better role management
CREATE TABLE users (
                       user_id VARCHAR(32) PRIMARY KEY,
                       school_id VARCHAR(32) NOT NULL,
                       username VARCHAR(100) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       salt VARCHAR(128) NOT NULL,
                       role ENUM('SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT', 'STAFF', 'LIBRARIAN', 'ACCOUNTANT') NOT NULL,
                       permissions JSON,
                       status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING_VERIFICATION') NOT NULL DEFAULT 'PENDING_VERIFICATION',
                       failed_login_attempts TINYINT UNSIGNED DEFAULT 0,
                       last_failed_login DATETIME NULL,
                       last_login DATETIME NULL,
                       password_reset_token VARCHAR(128) NULL,
                       password_reset_expires DATETIME NULL,
                       email_verification_token VARCHAR(128) NULL,
                       email_verified_at DATETIME NULL,
                       password_changed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                       must_change_password BOOLEAN DEFAULT FALSE,
                       two_factor_enabled BOOLEAN DEFAULT FALSE,
                       two_factor_secret VARCHAR(32) NULL,
                       created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                       updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       deleted_at DATETIME NULL,

                       CONSTRAINT fk_users_school
                           FOREIGN KEY (school_id) REFERENCES schools(school_id)
                               ON DELETE RESTRICT ON UPDATE CASCADE,

                       CONSTRAINT chk_user_email_format CHECK (
                           email REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$'
),
    CONSTRAINT chk_user_username_length CHECK (CHAR_LENGTH(username) >= 3),
    CONSTRAINT chk_user_failed_attempts CHECK (failed_login_attempts <= 10),

    UNIQUE KEY uniq_user_school_username (school_id, username),
    UNIQUE KEY uniq_user_school_email (school_id, email),
    INDEX idx_user_role_status (role, status),
    INDEX idx_user_last_login (last_login),
    INDEX idx_user_email_verification (email_verification_token)
) ENGINE=InnoDB;

-- New Contacts table for normalized guardian/emergency contacts
CREATE TABLE contacts (
                          contact_id VARCHAR(32) PRIMARY KEY,
                          school_id VARCHAR(32) NOT NULL,
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100) NOT NULL,
                          phone VARCHAR(20) NOT NULL,
                          email VARCHAR(255),
                          address_line1 VARCHAR(255),
                          address_line2 VARCHAR(255),
                          city VARCHAR(100),
                          state VARCHAR(100),
                          postal_code VARCHAR(20),
                          country CHAR(2) DEFAULT 'US',
                          relation ENUM('FATHER', 'MOTHER', 'GRANDFATHER', 'GRANDMOTHER', 'UNCLE', 'AUNT', 'GUARDIAN', 'EMERGENCY') NOT NULL,
                          occupation VARCHAR(100),
                          created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          deleted_at DATETIME NULL,

                          CONSTRAINT fk_contact_school
                              FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                  ON DELETE RESTRICT ON UPDATE CASCADE,

                          CONSTRAINT chk_contact_email CHECK (
                              email IS NULL OR email REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$'
),

    INDEX idx_contact_school (school_id),
    INDEX idx_contact_relation (relation)
) ENGINE=InnoDB;

-- Junction for student-parent/guardian relationships
CREATE TABLE student_contacts (
                                  student_contact_id VARCHAR(32) PRIMARY KEY,
                                  student_id VARCHAR(32) NOT NULL,
                                  contact_id VARCHAR(32) NOT NULL,
                                  is_primary BOOLEAN DEFAULT FALSE,
                                  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                  deleted_at DATETIME NULL,

                                  CONSTRAINT fk_student_contact_student
                                      FOREIGN KEY (student_id) REFERENCES students(student_id)
                                          ON DELETE CASCADE ON UPDATE CASCADE,
                                  CONSTRAINT fk_student_contact_contact
                                      FOREIGN KEY (contact_id) REFERENCES contacts(contact_id)
                                          ON DELETE CASCADE ON UPDATE CASCADE,

                                  UNIQUE KEY uniq_student_contact (student_id, contact_id),
                                  INDEX idx_student_contact_primary (is_primary)
) ENGINE=InnoDB;

-- Enhanced Departments with hierarchy support
CREATE TABLE departments (
                             department_id VARCHAR(32) PRIMARY KEY,
                             school_id VARCHAR(32) NOT NULL,
                             department_code VARCHAR(10) NOT NULL,
                             name VARCHAR(100) NOT NULL,
                             description TEXT,
                             parent_department_id VARCHAR(32) NULL, -- For hierarchical departments
                             head_staff_id VARCHAR(32) NULL,
                             budget_allocated DECIMAL(12, 2) UNSIGNED DEFAULT 0,
                             is_active BOOLEAN DEFAULT TRUE,
                             sort_order TINYINT UNSIGNED DEFAULT 0,
                             created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                             updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             deleted_at DATETIME NULL,

                             CONSTRAINT fk_dept_school
                                 FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                     ON DELETE RESTRICT ON UPDATE CASCADE,
                             CONSTRAINT fk_dept_parent
                                 FOREIGN KEY (parent_department_id) REFERENCES departments(department_id)
                                     ON DELETE SET NULL ON UPDATE CASCADE,

                             UNIQUE KEY uniq_dept_school_code (school_id, department_code),
                             INDEX idx_dept_parent (parent_department_id),
                             INDEX idx_dept_active_sort (is_active, sort_order)
) ENGINE=InnoDB;

-- Enhanced Designations
CREATE TABLE designations (
                              designation_id VARCHAR(32) PRIMARY KEY,
                              school_id VARCHAR(32) NOT NULL,
                              title VARCHAR(100) NOT NULL,
                              description TEXT,
                              department_id VARCHAR(32) NULL,
                              level_hierarchy TINYINT UNSIGNED DEFAULT 1, -- 1=Entry, 5=Senior, 10=Executive
                              min_salary DECIMAL(10, 2) UNSIGNED,
                              max_salary DECIMAL(10, 2) UNSIGNED,
                              is_active BOOLEAN DEFAULT TRUE,
                              created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                              updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              deleted_at DATETIME NULL,

                              CONSTRAINT fk_designation_school
                                  FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                      ON DELETE RESTRICT ON UPDATE CASCADE,
                              CONSTRAINT fk_designation_dept
                                  FOREIGN KEY (department_id) REFERENCES departments(department_id)
                                      ON DELETE SET NULL ON UPDATE CASCADE,

                              CONSTRAINT chk_designation_salary_range CHECK (
                                  (min_salary IS NULL AND max_salary IS NULL) OR
                                  (min_salary IS NOT NULL AND max_salary IS NOT NULL AND min_salary <= max_salary)
                                  ),
                              CONSTRAINT chk_designation_level CHECK (level_hierarchy BETWEEN 1 AND 10),

                              INDEX idx_designation_dept (department_id),
                              INDEX idx_designation_level (level_hierarchy)
) ENGINE=InnoDB;

-- Enhanced Staff with better employment tracking
CREATE TABLE staff (
                       staff_id VARCHAR(32) PRIMARY KEY,
                       school_id VARCHAR(32) NOT NULL,
                       user_id VARCHAR(32) NOT NULL UNIQUE,
                       staff_code VARCHAR(20) NOT NULL,
                       employee_number VARCHAR(50) UNIQUE, -- Official employee number
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       middle_name VARCHAR(100),
                       date_of_birth DATE,
                       gender ENUM('MALE', 'FEMALE', 'OTHER'),
                       marital_status ENUM('SINGLE', 'MARRIED', 'DIVORCED', 'WIDOWED'),
                       department_id VARCHAR(32),
                       designation_id VARCHAR(32),
                       join_date DATE NOT NULL,
                       probation_end_date DATE,
                       confirmation_date DATE,
                       resignation_date DATE,
                       last_working_date DATE,
                       employment_type ENUM('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERN') DEFAULT 'FULL_TIME',
                       salary DECIMAL(10, 2) UNSIGNED,
                       salary_currency CHAR(3) DEFAULT 'USD',
                       bank_account_number VARCHAR(50),
                       bank_name VARCHAR(100),
                       bank_routing_number VARCHAR(20),
                       tax_id VARCHAR(50), -- SSN/Tax ID
                       address_line1 VARCHAR(255),
                       address_line2 VARCHAR(255),
                       city VARCHAR(100),
                       state VARCHAR(100),
                       postal_code VARCHAR(20),
                       country CHAR(2) DEFAULT 'US',
                       personal_phone VARCHAR(20),
                       personal_email VARCHAR(255),
                       status ENUM('ACTIVE', 'INACTIVE', 'ON_LEAVE', 'RESIGNED', 'TERMINATED') DEFAULT 'ACTIVE',
                       profile_image_url VARCHAR(500),
                       created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                       updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       deleted_at DATETIME NULL,

                       CONSTRAINT fk_staff_school
                           FOREIGN KEY (school_id) REFERENCES schools(school_id)
                               ON DELETE RESTRICT ON UPDATE CASCADE,
                       CONSTRAINT fk_staff_user
                           FOREIGN KEY (user_id) REFERENCES users(user_id)
                               ON DELETE RESTRICT ON UPDATE CASCADE,
                       CONSTRAINT fk_staff_department
                           FOREIGN KEY (department_id) REFERENCES departments(department_id)
                               ON DELETE SET NULL ON UPDATE CASCADE,
                       CONSTRAINT fk_staff_designation
                           FOREIGN KEY (designation_id) REFERENCES designations(designation_id)
                               ON DELETE SET NULL ON UPDATE CASCADE,

                       CONSTRAINT chk_staff_employment_dates CHECK (
                           (resignation_date IS NULL OR join_date <= resignation_date) AND
                           (probation_end_date IS NULL OR probation_end_date >= join_date) AND
                           (confirmation_date IS NULL OR confirmation_date >= join_date)
                           ),
                       CONSTRAINT chk_staff_personal_email CHECK (
                           personal_email IS NULL OR
                           personal_email REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$'
),

    UNIQUE KEY uniq_staff_school_code (school_id, staff_code),
    INDEX idx_staff_department (department_id),
    INDEX idx_staff_designation (designation_id),
    INDEX idx_staff_status_join (status, join_date),
    INDEX idx_staff_name (last_name, first_name),
    FULLTEXT idx_staff_search (first_name, last_name, employee_number)
) ENGINE=InnoDB;

-- Add missing foreign key after staff table creation
ALTER TABLE departments
    ADD CONSTRAINT fk_dept_head
        FOREIGN KEY (head_staff_id) REFERENCES staff(staff_id)
            ON DELETE SET NULL ON UPDATE CASCADE;

-- Academic Sessions (Merged from academic_years and academic_sessions, with overlap check trigger)
CREATE TABLE academic_sessions (
                                   session_id VARCHAR(32) PRIMARY KEY,
                                   school_id VARCHAR(32) NOT NULL,
                                   session_code VARCHAR(10) NOT NULL, -- e.g., "2023-24"
                                   name VARCHAR(128) NOT NULL,
                                   start_date DATE NOT NULL,
                                   end_date DATE NOT NULL,
                                   is_current BOOLEAN DEFAULT FALSE,
                                   is_active BOOLEAN DEFAULT TRUE,
                                   created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                   updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                   deleted_at DATETIME NULL,

                                   CONSTRAINT fk_academic_session_school
                                       FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,

                                   CONSTRAINT chk_academic_session_dates CHECK (start_date < end_date),

                                   UNIQUE KEY uniq_academic_session_school_code (school_id, session_code),
                                   INDEX idx_academic_session_current (is_current, is_active),
                                   INDEX idx_academic_session_dates (start_date, end_date)
) ENGINE=InnoDB;

-- Enhanced Classes with capacity management (Merged from classes/school_classes, added session_id, deprecated section field)
CREATE TABLE classes (
                         class_id VARCHAR(32) PRIMARY KEY,
                         school_id VARCHAR(32) NOT NULL,
                         session_id VARCHAR(32) NOT NULL,
                         class_code VARCHAR(20) NOT NULL,
                         name VARCHAR(100) NOT NULL, -- e.g., "Grade 10"
    -- section VARCHAR(10) NOT NULL, -- Deprecated, use class_sections
                         classroom_number VARCHAR(20),
                         max_capacity TINYINT UNSIGNED DEFAULT 40,
                         current_strength TINYINT UNSIGNED DEFAULT 0,
                         is_active BOOLEAN DEFAULT TRUE,
                         start_date DATE,
                         end_date DATE,
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                         updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         deleted_at DATETIME NULL,

                         CONSTRAINT fk_class_school
                             FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                 ON DELETE RESTRICT ON UPDATE CASCADE,
                         CONSTRAINT fk_class_session
                             FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                 ON DELETE RESTRICT ON UPDATE CASCADE,

                         CONSTRAINT chk_class_capacity CHECK (
                             max_capacity > 0 AND current_strength <= max_capacity
                             ),
                         CONSTRAINT chk_class_dates CHECK (
                             start_date IS NULL OR end_date IS NULL OR start_date <= end_date
                             ),

                         UNIQUE KEY uniq_class_school_session_name (school_id, session_id, name),
                         INDEX idx_class_session_active (session_id, is_active)
) ENGINE=InnoDB;

-- Class Sections (Separate for better management)
CREATE TABLE class_sections (
                                section_id VARCHAR(32) PRIMARY KEY,
                                school_id VARCHAR(32) NOT NULL,
                                session_id VARCHAR(32) NOT NULL,
                                class_id VARCHAR(32) NOT NULL,
                                class_teacher_id VARCHAR(32) NULL,
                                assistant_teacher_id VARCHAR(32) NULL,
                                code VARCHAR(10) NOT NULL, -- e.g., "A"
                                name VARCHAR(100),
                                max_capacity TINYINT UNSIGNED DEFAULT 40,
                                current_strength TINYINT UNSIGNED DEFAULT 0,
                                is_active BOOLEAN DEFAULT TRUE,
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                deleted_at DATETIME NULL,

                                CONSTRAINT fk_section_school
                                    FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                        ON DELETE RESTRICT ON UPDATE CASCADE,
                                CONSTRAINT fk_section_session
                                    FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                        ON DELETE RESTRICT ON UPDATE CASCADE,
                                CONSTRAINT fk_section_class
                                    FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                        ON DELETE CASCADE ON UPDATE CASCADE,
                                CONSTRAINT fk_section_teacher
                                    FOREIGN KEY (class_teacher_id) REFERENCES staff(staff_id)
                                        ON DELETE SET NULL ON UPDATE CASCADE,
                                CONSTRAINT fk_section_assistant_teacher
                                    FOREIGN KEY (assistant_teacher_id) REFERENCES staff(staff_id)
                                        ON DELETE SET NULL ON UPDATE CASCADE,

                                UNIQUE KEY uniq_section_school_session_code (school_id, session_id, class_id, code),
                                INDEX idx_section_class_active (class_id, is_active)
) ENGINE=InnoDB;

-- Enhanced Students with academic tracking (Removed denormalized guardian, use student_contacts)
CREATE TABLE students (
                          student_id VARCHAR(32) PRIMARY KEY,
                          school_id VARCHAR(32) NOT NULL,
                          user_id VARCHAR(32) NOT NULL UNIQUE,
                          student_code VARCHAR(20) NOT NULL,
                          admission_number VARCHAR(50) UNIQUE,
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100) NOT NULL,
                          middle_name VARCHAR(100),
                          date_of_birth DATE NOT NULL,
                          gender ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
                          blood_group ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'),
                          nationality VARCHAR(100),
                          religion VARCHAR(100),
                          caste_category ENUM('GENERAL', 'OBC', 'SC', 'ST', 'OTHER'),
                          previous_school_name VARCHAR(255),
                          previous_class VARCHAR(50),
                          transfer_certificate_number VARCHAR(100),
                          admission_date DATE NOT NULL,
    -- academic_year_admitted YEAR NOT NULL, -- Deprecated, use session from enrollment
                          medical_conditions TEXT,
                          allergies TEXT,
                          medications TEXT,
                          transportation_mode ENUM('SCHOOL_BUS', 'PRIVATE', 'WALKING', 'PUBLIC_TRANSPORT') DEFAULT 'PRIVATE',
                          bus_route_id VARCHAR(32) NULL, -- Assuming no bus_routes table yet
                          fee_category VARCHAR(50) DEFAULT 'REGULAR',
                          scholarship_percentage DECIMAL(5, 2) DEFAULT 0,
                          status ENUM('ACTIVE', 'INACTIVE', 'GRADUATED', 'TRANSFERRED', 'DROPPED') DEFAULT 'ACTIVE',
                          graduation_date DATE,
                          leaving_reason VARCHAR(255),
                          profile_image_url VARCHAR(500),
                          created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          deleted_at DATETIME NULL,

                          CONSTRAINT fk_student_school
                              FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                  ON DELETE RESTRICT ON UPDATE CASCADE,
                          CONSTRAINT fk_student_user
                              FOREIGN KEY (user_id) REFERENCES users(user_id)
                                  ON DELETE RESTRICT ON UPDATE CASCADE,

                          CONSTRAINT chk_student_admission_dates CHECK (
                              (graduation_date IS NULL OR admission_date <= graduation_date)
                              ),
                          CONSTRAINT chk_student_scholarship CHECK (
                              scholarship_percentage BETWEEN 0 AND 100
                              ),

                          UNIQUE KEY uniq_student_school_code (school_id, student_code),
                          INDEX idx_student_status_admission (status, admission_date),
                          FULLTEXT idx_student_search (first_name, last_name, admission_number)
) ENGINE=InnoDB;

-- Class Enrollments (Updated to use session_id instead of YEAR)
CREATE TABLE class_enrollments (
                                   enrollment_id VARCHAR(32) PRIMARY KEY,
                                   school_id VARCHAR(32) NOT NULL,
                                   student_id VARCHAR(32) NOT NULL,
                                   class_id VARCHAR(32) NOT NULL,
                                   section_id VARCHAR(32) NOT NULL,
                                   session_id VARCHAR(32) NOT NULL,
                                   enrollment_date DATE NOT NULL,
                                   status ENUM('ENROLLED', 'DROPPED', 'TRANSFERRED', 'COMPLETED') DEFAULT 'ENROLLED',
                                   roll_number VARCHAR(20),
                                   created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                   updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                   deleted_at DATETIME NULL,

                                   CONSTRAINT fk_enrollment_school
                                       FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,
                                   CONSTRAINT fk_enrollment_student
                                       FOREIGN KEY (student_id) REFERENCES students(student_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,
                                   CONSTRAINT fk_enrollment_class
                                       FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,
                                   CONSTRAINT fk_enrollment_section
                                       FOREIGN KEY (section_id) REFERENCES class_sections(section_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,
                                   CONSTRAINT fk_enrollment_session
                                       FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,

                                   UNIQUE KEY uniq_student_session_class_section (student_id, session_id, class_id, section_id),
                                   UNIQUE KEY uniq_roll_number_session_class_section (session_id, class_id, section_id, roll_number),
                                   INDEX idx_enrollment_status (status),
                                   INDEX idx_enrollment_session (session_id)
) ENGINE=InnoDB;

-- Enhanced Subjects with curriculum mapping (Merged, added session_id)
CREATE TABLE subjects (
                          subject_id VARCHAR(32) PRIMARY KEY,
                          school_id VARCHAR(32) NOT NULL,
                          session_id VARCHAR(32) NOT NULL,
                          class_id VARCHAR(32) NOT NULL,
                          subject_code VARCHAR(20) NOT NULL,
                          name VARCHAR(100) NOT NULL,
                          description TEXT,
                          subject_type ENUM('CORE', 'ELECTIVE', 'EXTRA_CURRICULAR') DEFAULT 'CORE',
                          credit_hours DECIMAL(3, 1) UNSIGNED DEFAULT 1.0,
                          theory_hours DECIMAL(3, 1) UNSIGNED DEFAULT 0,
                          practical_hours DECIMAL(3, 1) UNSIGNED DEFAULT 0,
                          assigned_teacher_id VARCHAR(32) NULL,
                          syllabus_url VARCHAR(500),
                          is_gradable BOOLEAN DEFAULT TRUE,
                          max_marks DECIMAL(5, 1) UNSIGNED DEFAULT 100,
                          pass_marks DECIMAL(5, 1) UNSIGNED DEFAULT 35,
                          is_active BOOLEAN DEFAULT TRUE,
                          sort_order TINYINT UNSIGNED DEFAULT 0,
                          created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          deleted_at DATETIME NULL,

                          CONSTRAINT fk_subject_school
                              FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                  ON DELETE RESTRICT ON UPDATE CASCADE,
                          CONSTRAINT fk_subject_session
                              FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                  ON DELETE RESTRICT ON UPDATE CASCADE,
                          CONSTRAINT fk_subject_class
                              FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                  ON DELETE CASCADE ON UPDATE CASCADE,
                          CONSTRAINT fk_subject_teacher
                              FOREIGN KEY (assigned_teacher_id) REFERENCES staff(staff_id)
                                  ON DELETE SET NULL ON UPDATE CASCADE,

                          CONSTRAINT chk_subject_hours CHECK (
                              credit_hours = theory_hours + practical_hours
                              ),
                          CONSTRAINT chk_subject_marks CHECK (
                              pass_marks <= max_marks AND max_marks > 0 AND pass_marks >= 0
                              ),

                          UNIQUE KEY uniq_subject_session_class_code (session_id, class_id, subject_code),
                          INDEX idx_subject_teacher (assigned_teacher_id),
                          INDEX idx_subject_type_active (subject_type, is_active)
) ENGINE=InnoDB;

-- School Subscriptions
CREATE TABLE school_subscriptions (
                                      subscription_id VARCHAR(32) PRIMARY KEY,
                                      school_id VARCHAR(32) NOT NULL,
                                      plan_id VARCHAR(32) NOT NULL,
                                      start_date DATE NOT NULL,
                                      end_date DATE NOT NULL,
                                      status ENUM('ACTIVE', 'EXPIRED', 'CANCELLED', 'SUSPENDED') DEFAULT 'ACTIVE',
                                      billing_cycle ENUM('MONTHLY', 'YEARLY') DEFAULT 'MONTHLY',
                                      amount DECIMAL(10, 2) UNSIGNED NOT NULL,
                                      currency_code CHAR(3) DEFAULT 'USD',
                                      auto_renewal BOOLEAN DEFAULT TRUE,
                                      payment_method ENUM('CREDIT_CARD', 'BANK_TRANSFER', 'CHECK', 'CASH') DEFAULT 'CREDIT_CARD',
                                      next_billing_date DATE,
                                      created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                      updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                      deleted_at DATETIME NULL,

                                      CONSTRAINT fk_subscription_school
                                          FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                              ON DELETE RESTRICT ON UPDATE CASCADE,
                                      CONSTRAINT fk_subscription_plan
                                          FOREIGN KEY (plan_id) REFERENCES subscription_plans(plan_id)
                                              ON DELETE RESTRICT ON UPDATE CASCADE,

                                      CONSTRAINT chk_subscription_dates CHECK (start_date <= end_date),
                                      CONSTRAINT chk_subscription_amount CHECK (amount > 0),

                                      INDEX idx_subscription_status_dates (status, start_date, end_date),
                                      INDEX idx_subscription_billing (next_billing_date, auto_renewal)
) ENGINE=InnoDB;

-- Fees Structure (Updated to use session_id)
CREATE TABLE fee_structures (
                                fee_structure_id VARCHAR(32) PRIMARY KEY,
                                school_id VARCHAR(32) NOT NULL,
                                class_id VARCHAR(32) NOT NULL,
                                session_id VARCHAR(32) NOT NULL,
                                fee_type ENUM('TUITION', 'ADMISSION', 'EXAMINATION', 'LIBRARY', 'TRANSPORT', 'MISCELLANEOUS') NOT NULL,
                                fee_name VARCHAR(100) NOT NULL,
                                amount DECIMAL(10, 2) UNSIGNED NOT NULL,
                                currency_code CHAR(3) DEFAULT 'USD',
                                is_mandatory BOOLEAN DEFAULT TRUE,
                                due_date DATE,
                                installments_allowed BOOLEAN DEFAULT FALSE,
                                max_installments TINYINT UNSIGNED DEFAULT 1,
                                late_fee_percentage DECIMAL(5, 2) DEFAULT 0,
                                is_active BOOLEAN DEFAULT TRUE,
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                deleted_at DATETIME NULL,

                                CONSTRAINT fk_fee_structure_school
                                    FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                        ON DELETE RESTRICT ON UPDATE CASCADE,
                                CONSTRAINT fk_fee_structure_class
                                    FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                        ON DELETE CASCADE ON UPDATE CASCADE,
                                CONSTRAINT fk_fee_structure_session
                                    FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                        ON DELETE RESTRICT ON UPDATE CASCADE,

                                CONSTRAINT chk_fee_amount CHECK (amount > 0),
                                CONSTRAINT chk_fee_installments CHECK (max_installments BETWEEN 1 AND 12),
                                CONSTRAINT chk_late_fee_percentage CHECK (late_fee_percentage BETWEEN 0 AND 100),

                                UNIQUE KEY uniq_fee_structure_class_session_type (class_id, session_id, fee_type, fee_name),
                                INDEX idx_fee_structure_type (fee_type, is_active),
                                INDEX idx_fee_structure_due_date (due_date)
) ENGINE=InnoDB;

-- Examinations (Updated to use session_id)
CREATE TABLE examinations (
                              exam_id VARCHAR(32) PRIMARY KEY,
                              school_id VARCHAR(32) NOT NULL,
                              class_id VARCHAR(32) NOT NULL,
                              session_id VARCHAR(32) NOT NULL,
                              exam_name VARCHAR(100) NOT NULL,
                              exam_type ENUM('UNIT_TEST', 'MONTHLY', 'QUARTERLY', 'HALF_YEARLY', 'ANNUAL', 'FINAL') NOT NULL,
                              start_date DATE NOT NULL,
                              end_date DATE NOT NULL,
                              result_declaration_date DATE,
                              max_marks DECIMAL(5, 1) UNSIGNED DEFAULT 100,
                              pass_percentage DECIMAL(5, 2) DEFAULT 35.00,
                              grade_system ENUM('PERCENTAGE', 'GRADE_POINTS', 'LETTER_GRADE') DEFAULT 'PERCENTAGE',
                              is_published BOOLEAN DEFAULT FALSE,
                              is_active BOOLEAN DEFAULT TRUE,
                              created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                              updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              deleted_at DATETIME NULL,

                              CONSTRAINT fk_exam_school
                                  FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                      ON DELETE RESTRICT ON UPDATE CASCADE,
                              CONSTRAINT fk_exam_class
                                  FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                      ON DELETE CASCADE ON UPDATE CASCADE,
                              CONSTRAINT fk_exam_session
                                  FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                      ON DELETE RESTRICT ON UPDATE CASCADE,

                              CONSTRAINT chk_exam_dates CHECK (start_date <= end_date),
                              CONSTRAINT chk_exam_result_date CHECK (
                                  result_declaration_date IS NULL OR result_declaration_date >= end_date
                                  ),
                              CONSTRAINT chk_exam_marks CHECK (max_marks > 0),
                              CONSTRAINT chk_exam_pass_percentage CHECK (pass_percentage BETWEEN 0 AND 100),

                              INDEX idx_exam_class_session_type (class_id, session_id, exam_type),
                              INDEX idx_exam_dates (start_date, end_date),
                              INDEX idx_exam_published (is_published, is_active)
) ENGINE=InnoDB;

-- Attendance (Added section_id)
CREATE TABLE attendance (
                            attendance_id VARCHAR(32) PRIMARY KEY,
                            school_id VARCHAR(32) NOT NULL,
                            student_id VARCHAR(32) NOT NULL,
                            class_id VARCHAR(32) NOT NULL,
                            section_id VARCHAR(32) NOT NULL,
                            attendance_date DATE NOT NULL,
                            status ENUM('PRESENT', 'ABSENT', 'LATE', 'HALF_DAY', 'EXCUSED') NOT NULL,
                            marked_by VARCHAR(32) NOT NULL, -- staff_id
                            marked_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                            notes TEXT,
                            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                            updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            deleted_at DATETIME NULL,

                            CONSTRAINT fk_attendance_school
                                FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                    ON DELETE RESTRICT ON UPDATE CASCADE,
                            CONSTRAINT fk_attendance_student
                                FOREIGN KEY (student_id) REFERENCES students(student_id)
                                    ON DELETE CASCADE ON UPDATE CASCADE,
                            CONSTRAINT fk_attendance_class
                                FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                    ON DELETE CASCADE ON UPDATE CASCADE,
                            CONSTRAINT fk_attendance_section
                                FOREIGN KEY (section_id) REFERENCES class_sections(section_id)
                                    ON DELETE CASCADE ON UPDATE CASCADE,
                            CONSTRAINT fk_attendance_marked_by
                                FOREIGN KEY (marked_by) REFERENCES staff(staff_id)
                                    ON DELETE RESTRICT ON UPDATE CASCADE,

                            UNIQUE KEY uniq_attendance_student_date (student_id, attendance_date),
                            INDEX idx_attendance_date_status (attendance_date, status),
                            INDEX idx_attendance_class_section_date (class_id, section_id, attendance_date),
                            INDEX idx_attendance_marked_by (marked_by)
) ENGINE=InnoDB PARTITION BY RANGE (YEAR(attendance_date)) (
    PARTITION p2020 VALUES LESS THAN (2021),
    PARTITION p2021 VALUES LESS THAN (2022),
    PARTITION p2022 VALUES LESS THAN (2023),
    PARTITION p2023 VALUES LESS THAN (2024),
    PARTITION p2024 VALUES LESS THAN (2025),
    PARTITION p2025 VALUES LESS THAN (2026),
    PARTITION pmax VALUES LESS THAN MAXVALUE
);

-- Calendar Events (Uncommented FKs, updated references)
CREATE TABLE calendar_events (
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
                                 deleted_at DATETIME NULL,

    -- Foreign key constraints
                                 FOREIGN KEY (school_id) REFERENCES schools(school_id) ON DELETE CASCADE,
                                 FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id) ON DELETE SET NULL,
                                 FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE RESTRICT,
                                 FOREIGN KEY (target_class_id) REFERENCES classes(class_id) ON DELETE SET NULL,
                                 FOREIGN KEY (target_teacher_id) REFERENCES staff(staff_id) ON DELETE SET NULL,
                                 FOREIGN KEY (target_student_id) REFERENCES students(student_id) ON DELETE SET NULL,

                                 INDEX idx_calendar_school (school_id),
                                 INDEX idx_calendar_session (session_id),
                                 INDEX idx_calendar_type (event_type),
                                 INDEX idx_calendar_audience (audience_type),
                                 INDEX idx_calendar_dates (start_date, end_date),
                                 INDEX idx_calendar_status (status),
                                 INDEX idx_calendar_created_by (created_by),
                                 INDEX idx_calendar_target_class (target_class_id),
                                 INDEX idx_calendar_target_teacher (target_teacher_id),
                                 INDEX idx_calendar_target_student (target_student_id)
);

-- Homeworks (Updated with section_id)
CREATE TABLE homeworks (
                           homework_id VARCHAR(32) NOT NULL PRIMARY KEY,
                           school_id VARCHAR(32) NOT NULL,
                           session_id VARCHAR(32) NOT NULL,
                           class_id VARCHAR(32) NOT NULL,
                           section_id VARCHAR(32) NOT NULL,
                           subject_id VARCHAR(32) NOT NULL,
                           teacher_id VARCHAR(32) NOT NULL,
                           title VARCHAR(200) NOT NULL,
                           description TEXT,
                           due_date DATE NOT NULL,
                           status ENUM('ASSIGNED', 'CLOSED') NOT NULL DEFAULT 'ASSIGNED',
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                           updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           deleted_at DATETIME NULL,

                           CONSTRAINT fk_homework_school
                               FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT fk_homework_session
                               FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT fk_homework_class
                               FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT fk_homework_section
                               FOREIGN KEY (section_id) REFERENCES class_sections(section_id)
                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT fk_homework_subject
                               FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT fk_homework_teacher
                               FOREIGN KEY (teacher_id) REFERENCES staff(staff_id)
                                   ON DELETE RESTRICT ON UPDATE CASCADE,

                           INDEX idx_hw_school (school_id),
                           INDEX idx_hw_session (session_id),
                           INDEX idx_hw_class_section (class_id, section_id),
                           INDEX idx_hw_subject (subject_id),
                           INDEX idx_hw_teacher (teacher_id),
                           INDEX idx_hw_due_date (due_date),
                           INDEX idx_hw_status (status)
) ENGINE=InnoDB;

-- Homework Submissions
CREATE TABLE homework_submissions (
                                      submission_id VARCHAR(32) NOT NULL PRIMARY KEY,
                                      school_id VARCHAR(32) NOT NULL,
                                      homework_id VARCHAR(32) NOT NULL,
                                      student_id VARCHAR(32) NOT NULL,
                                      attachment_url VARCHAR(512),
                                      notes TEXT,
                                      status ENUM('SUBMITTED', 'LATE', 'REVIEWED', 'REJECTED') NOT NULL DEFAULT 'SUBMITTED',
                                      submitted_at DATETIME,
                                      graded_at DATETIME,
                                      graded_by VARCHAR(32),
                                      grade VARCHAR(32),
                                      feedback TEXT,
                                      created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                      updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                      deleted_at DATETIME NULL,

                                      CONSTRAINT fk_hw_sub_school
                                          FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                              ON DELETE RESTRICT ON UPDATE CASCADE,
                                      CONSTRAINT fk_hw_sub_homework
                                          FOREIGN KEY (homework_id) REFERENCES homeworks(homework_id)
                                              ON DELETE RESTRICT ON UPDATE CASCADE,
                                      CONSTRAINT fk_hw_sub_student
                                          FOREIGN KEY (student_id) REFERENCES students(student_id)
                                              ON DELETE RESTRICT ON UPDATE CASCADE,
                                      CONSTRAINT fk_hw_sub_graded_by
                                          FOREIGN KEY (graded_by) REFERENCES staff(staff_id)
                                              ON DELETE SET NULL ON UPDATE CASCADE,

                                      UNIQUE KEY uk_homework_student (homework_id, student_id),

                                      INDEX idx_hw_sub_school (school_id),
                                      INDEX idx_hw_sub_homework (homework_id),
                                      INDEX idx_hw_sub_student (student_id),
                                      INDEX idx_hw_sub_status (status),
                                      INDEX idx_hw_sub_submitted_at (submitted_at)
) ENGINE=InnoDB;

-- Student Session Transfers
CREATE TABLE student_session_transfers (
                                           transfer_id VARCHAR(32) NOT NULL PRIMARY KEY,
                                           school_id VARCHAR(32) NOT NULL,
                                           student_id VARCHAR(32) NOT NULL,
                                           from_session_id VARCHAR(32) NOT NULL,
                                           to_session_id VARCHAR(32) NOT NULL,
                                           from_class_id VARCHAR(32),
                                           from_section_id VARCHAR(32),
                                           to_class_id VARCHAR(32),
                                           to_section_id VARCHAR(32),
                                           type ENUM('PROMOTION', 'REPEATER', 'TRANSFER') NOT NULL,
                                           remarks TEXT,
                                           performed_by VARCHAR(32) NOT NULL,
                                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                           updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                           deleted_at DATETIME NULL,

                                           CONSTRAINT fk_sst_school
                                               FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                                           CONSTRAINT fk_sst_student
                                               FOREIGN KEY (student_id) REFERENCES students(student_id)
                                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                                           CONSTRAINT fk_sst_from_session
                                               FOREIGN KEY (from_session_id) REFERENCES academic_sessions(session_id)
                                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                                           CONSTRAINT fk_sst_to_session
                                               FOREIGN KEY (to_session_id) REFERENCES academic_sessions(session_id)
                                                   ON DELETE RESTRICT ON UPDATE CASCADE,
                                           CONSTRAINT fk_sst_from_class
                                               FOREIGN KEY (from_class_id) REFERENCES classes(class_id)
                                                   ON DELETE SET NULL ON UPDATE CASCADE,
                                           CONSTRAINT fk_sst_from_section
                                               FOREIGN KEY (from_section_id) REFERENCES class_sections(section_id)
                                                   ON DELETE SET NULL ON UPDATE CASCADE,
                                           CONSTRAINT fk_sst_to_class
                                               FOREIGN KEY (to_class_id) REFERENCES classes(class_id)
                                                   ON DELETE SET NULL ON UPDATE CASCADE,
                                           CONSTRAINT fk_sst_to_section
                                               FOREIGN KEY (to_section_id) REFERENCES class_sections(section_id)
                                                   ON DELETE SET NULL ON UPDATE CASCADE,
                                           CONSTRAINT fk_sst_performed_by
                                               FOREIGN KEY (performed_by) REFERENCES users(user_id)
                                                   ON DELETE RESTRICT ON UPDATE CASCADE,

                                           INDEX idx_sst_school (school_id),
                                           INDEX idx_sst_student (student_id),
                                           INDEX idx_sst_from_to (from_session_id, to_session_id),
                                           INDEX idx_sst_type (type),
                                           INDEX idx_sst_performed_by (performed_by)
) ENGINE=InnoDB;

-- Teacher Assignments (Updated with section_id)
CREATE TABLE teacher_assignments (
                                     assignment_id VARCHAR(32) NOT NULL PRIMARY KEY,
                                     school_id VARCHAR(32) NOT NULL,
                                     session_id VARCHAR(32) NOT NULL,
                                     class_id VARCHAR(32) NOT NULL,
                                     section_id VARCHAR(32) NULL,
                                     subject_id VARCHAR(32) NOT NULL,
                                     teacher_id VARCHAR(32) NOT NULL,
                                     primary_teacher BOOLEAN NOT NULL DEFAULT TRUE,
                                     start_date DATE,
                                     end_date DATE,
                                     created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                     updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                     deleted_at DATETIME NULL,

                                     CONSTRAINT fk_ta_school
                                         FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                             ON DELETE RESTRICT ON UPDATE CASCADE,
                                     CONSTRAINT fk_ta_session
                                         FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                             ON DELETE RESTRICT ON UPDATE CASCADE,
                                     CONSTRAINT fk_ta_class
                                         FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                             ON DELETE RESTRICT ON UPDATE CASCADE,
                                     CONSTRAINT fk_ta_section
                                         FOREIGN KEY (section_id) REFERENCES class_sections(section_id)
                                             ON DELETE SET NULL ON UPDATE CASCADE,
                                     CONSTRAINT fk_ta_subject
                                         FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
                                             ON DELETE RESTRICT ON UPDATE CASCADE,
                                     CONSTRAINT fk_ta_teacher
                                         FOREIGN KEY (teacher_id) REFERENCES staff(staff_id)
                                             ON DELETE RESTRICT ON UPDATE CASCADE,

                                     CONSTRAINT chk_ta_dates CHECK (
                                         start_date IS NULL OR end_date IS NULL OR start_date <= end_date
                                         ),

                                     INDEX idx_ta_school (school_id),
                                     INDEX idx_ta_session (session_id),
                                     INDEX idx_ta_teacher (teacher_id),
                                     INDEX idx_ta_class (class_id),
                                     INDEX idx_ta_section (section_id),
                                     INDEX idx_ta_subject (subject_id),
                                     INDEX idx_ta_dates (start_date, end_date)
) ENGINE=InnoDB;

-- Timetable Entries
CREATE TABLE timetable_entries (
                                   timetable_id VARCHAR(32) NOT NULL PRIMARY KEY,
                                   school_id VARCHAR(32) NOT NULL,
                                   session_id VARCHAR(32) NOT NULL,
                                   class_id VARCHAR(32) NOT NULL,
                                   section_id VARCHAR(32) NULL,
                                   subject_id VARCHAR(32) NOT NULL,
                                   teacher_id VARCHAR(32) NOT NULL,
                                   day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY') NOT NULL,
                                   period_number INT CHECK (period_number BETWEEN 1 AND 12),
                                   start_time TIME,
                                   end_time TIME,
                                   room VARCHAR(50),
                                   created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                   updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                   deleted_at DATETIME NULL,

                                   CONSTRAINT fk_tt_school
                                       FOREIGN KEY (school_id) REFERENCES schools(school_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,
                                   CONSTRAINT fk_tt_session
                                       FOREIGN KEY (session_id) REFERENCES academic_sessions(session_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,
                                   CONSTRAINT fk_tt_class
                                       FOREIGN KEY (class_id) REFERENCES classes(class_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,
                                   CONSTRAINT fk_tt_section
                                       FOREIGN KEY (section_id) REFERENCES class_sections(section_id)
                                           ON DELETE SET NULL ON UPDATE CASCADE,
                                   CONSTRAINT fk_tt_subject
                                       FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,
                                   CONSTRAINT fk_tt_teacher
                                       FOREIGN KEY (teacher_id) REFERENCES staff(staff_id)
                                           ON DELETE RESTRICT ON UPDATE CASCADE,

                                   CONSTRAINT chk_tt_time CHECK (
                                       start_time IS NULL OR end_time IS NULL OR start_time < end_time
                                       ),

                                   INDEX idx_tt_school (school_id),
                                   INDEX idx_tt_session (session_id),
                                   INDEX idx_tt_class (class_id),
                                   INDEX idx_tt_section (section_id),
                                   INDEX idx_tt_teacher (teacher_id),
                                   INDEX idx_tt_day_period (day_of_week, period_number),
                                   INDEX idx_tt_time (start_time, end_time)
) ENGINE=InnoDB;

-- Performance Monitoring Tables
CREATE TABLE query_performance_log (
                                       log_id VARCHAR(32) PRIMARY KEY,
                                       query_type VARCHAR(100) NOT NULL,
                                       execution_time_ms INT UNSIGNED NOT NULL,
                                       rows_affected INT UNSIGNED DEFAULT 0,
                                       school_id VARCHAR(32) NULL,
                                       user_id VARCHAR(32) NULL,
                                       query_date DATETIME DEFAULT CURRENT_TIMESTAMP,

                                       INDEX idx_perf_log_date_type (query_date, query_type),
                                       INDEX idx_perf_log_execution_time (execution_time_ms)
) ENGINE=InnoDB;

CREATE TABLE system_health_metrics (
                                       metric_id VARCHAR(32) PRIMARY KEY,
                                       metric_name VARCHAR(100) NOT NULL,
                                       metric_value DECIMAL(15,4) NOT NULL,
                                       metric_unit VARCHAR(20),
                                       recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,

                                       INDEX idx_health_metrics_name_date (metric_name, recorded_at)
) ENGINE=InnoDB;

-- =========================
-- TRIGGERS FOR CUSTOM ID GENERATION (Updated for new tables)
-- =========================
DELIMITER $$

-- Platform Admins
CREATE TRIGGER trg_platform_admins_id
    BEFORE INSERT ON platform_admins
    FOR EACH ROW
BEGIN
    IF NEW.admin_id IS NULL OR NEW.admin_id = '' THEN
        SET NEW.admin_id = generate_custom_id_simple('PLATFORM_ADMIN', 'ADM', 3);
END IF;
END$$

-- Subscription Plans
CREATE TRIGGER trg_subscription_plans_id
    BEFORE INSERT ON subscription_plans
    FOR EACH ROW
BEGIN
    IF NEW.plan_id IS NULL OR NEW.plan_id = '' THEN
        SET NEW.plan_id = generate_custom_id_simple('SUBSCRIPTION_PLAN', 'PLN', 3);
END IF;
END$$

-- Schools
CREATE TRIGGER trg_schools_id
    BEFORE INSERT ON schools
    FOR EACH ROW
BEGIN
    IF NEW.school_id IS NULL OR NEW.school_id = '' THEN
        SET NEW.school_id = generate_custom_id_simple('SCHOOL', 'SCH', 3);
END IF;
IF NEW.school_code IS NULL OR NEW.school_code = '' THEN
        SET NEW.school_code = generate_custom_id_simple('SCHOOL_CODE', 'SC', 4);
END IF;
END$$

-- Users
CREATE TRIGGER trg_users_id
    BEFORE INSERT ON users
    FOR EACH ROW
BEGIN
    IF NEW.user_id IS NULL OR NEW.user_id = '' THEN
        SET NEW.user_id = generate_custom_id('USER', 'USR', 4, NEW.school_id);
END IF;
END$$

-- Contacts
CREATE TRIGGER trg_contacts_id
    BEFORE INSERT ON contacts
    FOR EACH ROW
BEGIN
    IF NEW.contact_id IS NULL OR NEW.contact_id = '' THEN
        SET NEW.contact_id = generate_custom_id('CONTACT', 'CNT', 4, NEW.school_id);
END IF;
END$$

-- Student Contacts
CREATE TRIGGER trg_student_contacts_id
    BEFORE INSERT ON student_contacts
    FOR EACH ROW
BEGIN
    IF NEW.student_contact_id IS NULL OR NEW.student_contact_id = '' THEN
        SET NEW.student_contact_id = generate_custom_id_simple('STUDENT_CONTACT', 'SCN', 4);
END IF;
END$$

-- Departments
CREATE TRIGGER trg_departments_id
    BEFORE INSERT ON departments
    FOR EACH ROW
BEGIN
    IF NEW.department_id IS NULL OR NEW.department_id = '' THEN
        SET NEW.department_id = generate_custom_id('DEPARTMENT', 'DPT', 3, NEW.school_id);
END IF;
IF NEW.department_code IS NULL OR NEW.department_code = '' THEN
        SET NEW.department_code = generate_custom_id('DEPT_CODE', 'D', 2, NEW.school_id);
END IF;
END$$

-- Designations
CREATE TRIGGER trg_designations_id
    BEFORE INSERT ON designations
    FOR EACH ROW
BEGIN
    IF NEW.designation_id IS NULL OR NEW.designation_id = '' THEN
        SET NEW.designation_id = generate_custom_id('DESIGNATION', 'DSG', 3, NEW.school_id);
END IF;
END$$

-- Staff
CREATE TRIGGER trg_staff_id
    BEFORE INSERT ON staff
    FOR EACH ROW
BEGIN
    IF NEW.staff_id IS NULL OR NEW.staff_id = '' THEN
        SET NEW.staff_id = generate_custom_id('STAFF', 'STF', 4, NEW.school_id);
END IF;
IF NEW.staff_code IS NULL OR NEW.staff_code = '' THEN
        SET NEW.staff_code = generate_custom_id('STAFF_CODE', 'ST', 4, NEW.school_id);
END IF;
END$$

-- Academic Sessions
CREATE TRIGGER trg_academic_sessions_id
    BEFORE INSERT ON academic_sessions
    FOR EACH ROW
BEGIN
    IF NEW.session_id IS NULL OR NEW.session_id = '' THEN
        SET NEW.session_id = generate_custom_id('ACADEMIC_SESSION', 'AS', 3, NEW.school_id);
END IF;
END$$

-- Prevent overlapping sessions per school
CREATE TRIGGER trg_academic_session_overlap_insert
    BEFORE INSERT ON academic_sessions
    FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM academic_sessions
        WHERE school_id = NEW.school_id
        AND (NEW.start_date < end_date AND NEW.end_date > start_date)
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Session dates overlap with existing session';
END IF;
END$$

CREATE TRIGGER trg_academic_session_overlap_update
    BEFORE UPDATE ON academic_sessions
    FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM academic_sessions
        WHERE school_id = NEW.school_id
        AND session_id != OLD.session_id
        AND (NEW.start_date < end_date AND NEW.end_date > start_date)
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Session dates overlap with existing session';
END IF;
END$$

-- Ensure only one current session per school
CREATE TRIGGER trg_academic_session_current_insert
    BEFORE INSERT ON academic_sessions
    FOR EACH ROW
BEGIN
    IF NEW.is_current = TRUE THEN
    UPDATE academic_sessions
    SET is_current = FALSE
    WHERE school_id = NEW.school_id AND is_current = TRUE;
END IF;
END$$

CREATE TRIGGER trg_academic_session_current_update
    BEFORE UPDATE ON academic_sessions
    FOR EACH ROW
BEGIN
    IF NEW.is_current = TRUE AND OLD.is_current = FALSE THEN
    UPDATE academic_sessions
    SET is_current = FALSE
    WHERE school_id = NEW.school_id AND session_id != NEW.session_id;
END IF;
END$$

-- Classes
CREATE TRIGGER trg_classes_id
    BEFORE INSERT ON classes
    FOR EACH ROW
BEGIN
    IF NEW.class_id IS NULL OR NEW.class_id = '' THEN
        SET NEW.class_id = generate_custom_id('CLASS', 'CLS', 3, NEW.school_id);
END IF;
IF NEW.class_code IS NULL OR NEW.class_code = '' THEN
        SET NEW.class_code = generate_custom_id('CLASS_CODE', 'C', 3, NEW.school_id);
END IF;
END$$

-- Class Sections
CREATE TRIGGER trg_class_sections_id
    BEFORE INSERT ON class_sections
    FOR EACH ROW
BEGIN
    IF NEW.section_id IS NULL OR NEW.section_id = '' THEN
        SET NEW.section_id = generate_custom_id('CLASS_SECTION', 'CS', 3, NEW.school_id);
END IF;
END$$

-- Students
CREATE TRIGGER trg_students_id
    BEFORE INSERT ON students
    FOR EACH ROW
BEGIN
    IF NEW.student_id IS NULL OR NEW.student_id = '' THEN
        SET NEW.student_id = generate_custom_id('STUDENT', 'STU', 4, NEW.school_id);
END IF;
IF NEW.student_code IS NULL OR NEW.student_code = '' THEN
        SET NEW.student_code = generate_custom_id('STUDENT_CODE', 'S', 5, NEW.school_id);
END IF;
END$$

-- Class Enrollments
CREATE TRIGGER trg_class_enrollments_id
    BEFORE INSERT ON class_enrollments
    FOR EACH ROW
BEGIN
    IF NEW.enrollment_id IS NULL OR NEW.enrollment_id = '' THEN
        SET NEW.enrollment_id = generate_custom_id('ENROLLMENT', 'ENR', 4, NEW.school_id);
END IF;
END$$

-- Update section strength (fixed for sections)
CREATE TRIGGER trg_update_section_strength_insert
    AFTER INSERT ON class_enrollments
    FOR EACH ROW
BEGIN
    IF NEW.status = 'ENROLLED' THEN
    UPDATE class_sections
    SET current_strength = (
        SELECT COUNT(*)
        FROM class_enrollments
        WHERE section_id = NEW.section_id AND status = 'ENROLLED'
    )
    WHERE section_id = NEW.section_id;
    UPDATE classes c
    SET current_strength = (
        SELECT SUM(cs.current_strength)
        FROM class_sections cs
        WHERE cs.class_id = NEW.class_id
    )
    WHERE c.class_id = NEW.class_id;
END IF;
END$$

CREATE TRIGGER trg_update_section_strength_update
    AFTER UPDATE ON class_enrollments
    FOR EACH ROW
BEGIN
    UPDATE class_sections
    SET current_strength = (
        SELECT COUNT(*)
        FROM class_enrollments
        WHERE section_id = NEW.section_id AND status = 'ENROLLED'
    )
    WHERE section_id = NEW.section_id;
    UPDATE classes c
    SET current_strength = (
        SELECT SUM(cs.current_strength)
        FROM class_sections cs
        WHERE cs.class_id = NEW.class_id
    )
    WHERE c.class_id = NEW.class_id;
    END$$

    CREATE TRIGGER trg_update_section_strength_delete
        AFTER DELETE ON class_enrollments
        FOR EACH ROW
    BEGIN
        UPDATE class_sections
        SET current_strength = (
            SELECT COUNT(*)
            FROM class_enrollments
            WHERE section_id = OLD.section_id AND status = 'ENROLLED'
        )
        WHERE section_id = OLD.section_id;
        UPDATE classes c
        SET current_strength = (
            SELECT SUM(cs.current_strength)
            FROM class_sections cs
            WHERE cs.class_id = OLD.class_id
        )
        WHERE c.class_id = OLD.class_id;
        END$$

        -- Subjects
        CREATE TRIGGER trg_subjects_id
            BEFORE INSERT ON subjects
            FOR EACH ROW
        BEGIN
            IF NEW.subject_id IS NULL OR NEW.subject_id = '' THEN
        SET NEW.subject_id = generate_custom_id('SUBJECT', 'SUB', 3, NEW.school_id);
        END IF;
        IF NEW.subject_code IS NULL OR NEW.subject_code = '' THEN
        SET NEW.subject_code = generate_custom_id('SUBJECT_CODE', 'SU', 3, NEW.school_id);
    END IF;
    END$$

    -- School Subscriptions
    CREATE TRIGGER trg_school_subscriptions_id
        BEFORE INSERT ON school_subscriptions
        FOR EACH ROW
    BEGIN
        IF NEW.subscription_id IS NULL OR NEW.subscription_id = '' THEN
        SET NEW.subscription_id = generate_custom_id('SUBSCRIPTION', 'SUB', 4, NEW.school_id);
    END IF;
    END$$

    -- Fee Structures
    CREATE TRIGGER trg_fee_structures_id
        BEFORE INSERT ON fee_structures
        FOR EACH ROW
    BEGIN
        IF NEW.fee_structure_id IS NULL OR NEW.fee_structure_id = '' THEN
        SET NEW.fee_structure_id = generate_custom_id('FEE_STRUCTURE', 'FS', 4, NEW.school_id);
    END IF;
    END$$

    -- Examinations
    CREATE TRIGGER trg_examinations_id
        BEFORE INSERT ON examinations
        FOR EACH ROW
    BEGIN
        IF NEW.exam_id IS NULL OR NEW.exam_id = '' THEN
        SET NEW.exam_id = generate_custom_id('EXAMINATION', 'EXM', 4, NEW.school_id);
    END IF;
    END$$

    -- Attendance
    CREATE TRIGGER trg_attendance_id
        BEFORE INSERT ON attendance
        FOR EACH ROW
    BEGIN
        IF NEW.attendance_id IS NULL OR NEW.attendance_id = '' THEN
        SET NEW.attendance_id = generate_custom_id('ATTENDANCE', 'ATT', 6, NEW.school_id);
    END IF;
    END$$

    -- Calendar Events
    CREATE TRIGGER trg_calendar_events_id
        BEFORE INSERT ON calendar_events
        FOR EACH ROW
    BEGIN
        IF NEW.event_id IS NULL OR NEW.event_id = '' THEN
        SET NEW.event_id = generate_custom_id('CALENDAR_EVENT', 'CEV', 4, NEW.school_id);
    END IF;
    END$$

    -- Homeworks
    CREATE TRIGGER trg_homeworks_id
        BEFORE INSERT ON homeworks
        FOR EACH ROW
    BEGIN
        IF NEW.homework_id IS NULL OR NEW.homework_id = '' THEN
        SET NEW.homework_id = generate_custom_id('HOMEWORK', 'HW', 4, NEW.school_id);
    END IF;
    END$$

    -- Homework Submissions
    CREATE TRIGGER trg_homework_submissions_id
        BEFORE INSERT ON homework_submissions
        FOR EACH ROW
    BEGIN
        IF NEW.submission_id IS NULL OR NEW.submission_id = '' THEN
        SET NEW.submission_id = generate_custom_id('HOMEWORK_SUBMISSION', 'HS', 4, NEW.school_id);
    END IF;
    END$$

    -- Student Session Transfers
    CREATE TRIGGER trg_student_session_transfers_id
        BEFORE INSERT ON student_session_transfers
        FOR EACH ROW
    BEGIN
        IF NEW.transfer_id IS NULL OR NEW.transfer_id = '' THEN
        SET NEW.transfer_id = generate_custom_id('STUDENT_TRANSFER', 'ST', 4, NEW.school_id);
    END IF;
    END$$

    -- Teacher Assignments
    CREATE TRIGGER trg_teacher_assignments_id
        BEFORE INSERT ON teacher_assignments
        FOR EACH ROW
    BEGIN
        IF NEW.assignment_id IS NULL OR NEW.assignment_id = '' THEN
        SET NEW.assignment_id = generate_custom_id('TEACHER_ASSIGNMENT', 'TA', 4, NEW.school_id);
    END IF;
    END$$

    -- Timetable Entries
    CREATE TRIGGER trg_timetable_entries_id
        BEFORE INSERT ON timetable_entries
        FOR EACH ROW
    BEGIN
        IF NEW.timetable_id IS NULL OR NEW.timetable_id = '' THEN
        SET NEW.timetable_id = generate_custom_id('TIMETABLE_ENTRY', 'TT', 4, NEW.school_id);
    END IF;
    END$$

    DELIMITER ;

-- =========================
-- INDEXES FOR PERFORMANCE OPTIMIZATION
-- =========================

    CREATE INDEX idx_users_password_reset ON users(password_reset_token, password_reset_expires);
    CREATE INDEX idx_users_two_factor ON users(two_factor_enabled, two_factor_secret);
    CREATE INDEX idx_staff_employment_type ON staff(employment_type, status);
    CREATE INDEX idx_students_transportation ON students(transportation_mode, bus_route_id);
    CREATE INDEX idx_classes_session_section ON classes(session_id, name);
    CREATE INDEX idx_enrollment_student_session ON class_enrollments(student_id, session_id, status);
    CREATE INDEX idx_subjects_class_type ON subjects(class_id, subject_type, is_active);

    -- =========================
-- VIEWS FOR COMMON QUERIES (Consolidated)
-- =========================

    -- Active students with class/section information
    CREATE VIEW v_active_students AS
    SELECT
        s.student_id,
        s.student_code,
        s.first_name,
        s.last_name,
        s.admission_number,
        s.school_id,
        c.class_id,
        c.name AS class_name,
        cs.code AS section_code,
        ce.session_id,
        ce.roll_number,
        ce.enrollment_date
    FROM students s
             JOIN class_enrollments ce ON s.student_id = ce.student_id
             JOIN classes c ON ce.class_id = c.class_id
             JOIN class_sections cs ON ce.section_id = cs.section_id
    WHERE s.status = 'ACTIVE'
      AND ce.status = 'ENROLLED'
      AND c.is_active = TRUE
      AND cs.is_active = TRUE
      AND s.deleted_at IS NULL;

    -- Staff with department and designation details
    CREATE VIEW v_staff_details AS
    SELECT
        s.staff_id,
        s.staff_code,
        s.first_name,
        s.last_name,
        s.employee_number,
        s.school_id,
        d.name AS department_name,
        des.title AS designation_title,
        s.employment_type,
        s.status,
        s.join_date,
        s.salary
    FROM staff s
             LEFT JOIN departments d ON s.department_id = d.department_id
             LEFT JOIN designations des ON s.designation_id = des.designation_id
    WHERE s.deleted_at IS NULL;

    -- Class summary with section count (Consolidated from duplicates)
    CREATE VIEW v_class_section_summary AS
    SELECT
        c.class_id,
        c.school_id,
        c.session_id,
        c.name AS class_name,
        c.class_code,
        c.max_capacity,
        c.current_strength,
        c.is_active,
        s.name AS school_name,
        sess.session_code,
        sess.name AS session_name,
        COUNT(cs.section_id) AS section_count
    FROM classes c
             JOIN schools s ON c.school_id = s.school_id
             JOIN academic_sessions sess ON c.session_id = sess.session_id
             LEFT JOIN class_sections cs ON c.class_id = cs.class_id AND cs.is_active = TRUE
    WHERE c.is_active = TRUE AND c.deleted_at IS NULL
    GROUP BY c.class_id;

    -- Active Academic Sessions
    CREATE VIEW v_active_academic_sessions AS
    SELECT
        sess.*,
        s.name AS school_name,
        DATEDIFF(sess.end_date, sess.start_date) AS session_duration_days,
        CASE
            WHEN CURDATE() BETWEEN sess.start_date AND sess.end_date THEN 'CURRENT'
            WHEN CURDATE() < sess.start_date THEN 'UPCOMING'
            ELSE 'PAST'
            END AS session_status
    FROM academic_sessions sess
             JOIN schools s ON sess.school_id = s.school_id
    WHERE sess.is_active = TRUE AND sess.deleted_at IS NULL
    ORDER BY sess.start_date DESC;

    -- Teacher Assignment Summary
    CREATE VIEW v_teacher_assignments_summary AS
    SELECT
        ta.assignment_id,
        ta.teacher_id,
        ta.school_id,
        ta.session_id,
        ta.class_id,
        ta.section_id,
        ta.subject_id,
        ta.primary_teacher,
        ta.start_date,
        ta.end_date,
        s.name AS school_name,
        sess.session_code,
        c.name AS class_name,
        cs.code AS section_code,
        cs.name AS section_name,
        sub.name AS subject_name,
        sub.subject_type,
        CASE
            WHEN ta.end_date IS NULL OR ta.end_date >= CURDATE() THEN 'ACTIVE'
            ELSE 'EXPIRED'
            END AS assignment_status
    FROM teacher_assignments ta
             JOIN schools s ON ta.school_id = s.school_id
             JOIN academic_sessions sess ON ta.session_id = sess.session_id
             JOIN classes c ON ta.class_id = c.class_id
             LEFT JOIN class_sections cs ON ta.section_id = cs.section_id
             JOIN subjects sub ON ta.subject_id = sub.subject_id
    WHERE ta.deleted_at IS NULL
    ORDER BY ta.teacher_id, ta.start_date;

    -- Homework Summary with Submission Count
    CREATE VIEW v_homework_summary AS
    SELECT
        h.homework_id,
        h.school_id,
        h.session_id,
        h.class_id,
        h.section_id,
        h.subject_id,
        h.teacher_id,
        h.title,
        h.due_date,
        h.status,
        s.name AS school_name,
        sess.session_code,
        c.name AS class_name,
        cs.code AS section_code,
        sub.name AS subject_name,
        COUNT(hs.submission_id) AS total_submissions,
        COUNT(CASE WHEN hs.status = 'SUBMITTED' THEN 1 END) AS submitted_count,
        COUNT(CASE WHEN hs.status = 'LATE' THEN 1 END) AS late_count,
        COUNT(CASE WHEN hs.status = 'REVIEWED' THEN 1 END) AS reviewed_count,
        CASE
            WHEN h.due_date < CURDATE() AND h.status = 'ASSIGNED' THEN 'OVERDUE'
            WHEN h.due_date = CURDATE() THEN 'DUE_TODAY'
            WHEN h.due_date = DATE_ADD(CURDATE(), INTERVAL 1 DAY) THEN 'DUE_TOMORROW'
            ELSE 'UPCOMING'
            END AS due_status
    FROM homeworks h
             JOIN schools s ON h.school_id = s.school_id
             JOIN academic_sessions sess ON h.session_id = sess.session_id
             JOIN classes c ON h.class_id = c.class_id
             JOIN class_sections cs ON h.section_id = cs.section_id
             JOIN subjects sub ON h.subject_id = sub.subject_id
             LEFT JOIN homework_submissions hs ON h.homework_id = hs.homework_id
    WHERE h.deleted_at IS NULL
    GROUP BY h.homework_id
    ORDER BY h.due_date ASC;

    -- Timetable Summary
    CREATE VIEW v_timetable_summary AS
    SELECT
        tt.timetable_id,
        tt.school_id,
        tt.session_id,
        tt.class_id,
        tt.section_id,
        tt.subject_id,
        tt.teacher_id,
        tt.day_of_week,
        tt.period_number,
        tt.start_time,
        tt.end_time,
        tt.room,
        s.name AS school_name,
        sess.session_code,
        c.name AS class_name,
        cs.code AS section_code,
        cs.name AS section_name,
        sub.name AS subject_name,
        sub.subject_type,
        TIME_TO_SEC(TIMEDIFF(tt.end_time, tt.start_time)) / 60 AS duration_minutes
    FROM timetable_entries tt
             JOIN schools s ON tt.school_id = s.school_id
             JOIN academic_sessions sess ON tt.session_id = sess.session_id
             JOIN classes c ON tt.class_id = c.class_id
             LEFT JOIN class_sections cs ON tt.section_id = cs.section_id
             JOIN subjects sub ON tt.subject_id = sub.subject_id
    WHERE tt.deleted_at IS NULL
    ORDER BY tt.day_of_week, tt.period_number, tt.start_time;

-- Active Calendar Events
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
    WHERE ce.status = 'ACTIVE' AND ce.deleted_at IS NULL;

-- Upcoming Calendar Events
    CREATE OR REPLACE VIEW upcoming_calendar_events AS
    SELECT
        ce.*,
        DATEDIFF(ce.start_date, CURDATE()) AS days_until_event
    FROM calendar_events ce
    WHERE ce.status = 'ACTIVE' AND ce.deleted_at IS NULL
      AND ce.start_date >= CURDATE()
      AND ce.start_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)
    ORDER BY ce.start_date ASC, ce.start_time ASC;

-- Overdue Calendar Events
    CREATE OR REPLACE VIEW overdue_calendar_events AS
    SELECT
        ce.*,
        DATEDIFF(CURDATE(), COALESCE(ce.end_date, ce.start_date)) AS days_overdue
    FROM calendar_events ce
    WHERE ce.status = 'ACTIVE' AND ce.deleted_at IS NULL
        AND (ce.end_date IS NULL AND ce.start_date < CURDATE())
       OR (ce.end_date IS NOT NULL AND ce.end_date < CURDATE())
    ORDER BY ce.start_date DESC;

    -- =========================
-- STORED PROCEDURES FOR COMMON OPERATIONS (Improved concurrency)
-- =========================

    DELIMITER $$
    -- Procedure to enroll student in class/section (With FOR UPDATE for concurrency)
    CREATE PROCEDURE sp_enroll_student(
        IN p_student_id VARCHAR(32),
        IN p_class_id VARCHAR(32),
        IN p_section_id VARCHAR(32),
        IN p_session_id VARCHAR(32),
        IN p_roll_number VARCHAR(20)
    )
    BEGIN
    DECLARE v_school_id VARCHAR(32);
    DECLARE v_max_capacity TINYINT UNSIGNED;
    DECLARE v_current_strength TINYINT UNSIGNED;
    DECLARE exit handler for sqlexception
    BEGIN
    ROLLBACK;
    RESIGNAL;
END;

START TRANSACTION;

-- Lock the section row
SELECT school_id, max_capacity, current_strength
INTO v_school_id, v_max_capacity, v_current_strength
FROM class_sections
WHERE section_id = p_section_id FOR UPDATE;

-- Check capacity
IF v_current_strength >= v_max_capacity THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Section is at full capacity';
END IF;

    -- Insert enrollment
INSERT INTO class_enrollments (
    school_id, student_id, class_id, section_id, session_id,
    enrollment_date, roll_number, status
) VALUES (
             v_school_id, p_student_id, p_class_id, p_section_id, p_session_id,
             CURDATE(), p_roll_number, 'ENROLLED'
         );

COMMIT;
END$$

-- Procedure to calculate attendance percentage
CREATE PROCEDURE sp_calculate_attendance(
    IN p_student_id VARCHAR(32),
    IN p_start_date DATE,
    IN p_end_date DATE,
    OUT p_attendance_percentage DECIMAL(5,2)
)
BEGIN
    DECLARE v_total_days INT DEFAULT 0;
    DECLARE v_present_days INT DEFAULT 0;

SELECT COUNT(*) INTO v_total_days
FROM attendance
WHERE student_id = p_student_id
  AND attendance_date BETWEEN p_start_date AND p_end_date
  AND deleted_at IS NULL;

SELECT COUNT(*) INTO v_present_days
FROM attendance
WHERE student_id = p_student_id
  AND attendance_date BETWEEN p_start_date AND p_end_date
  AND status IN ('PRESENT', 'LATE')
  AND deleted_at IS NULL;

IF v_total_days > 0 THEN
        SET p_attendance_percentage = ROUND((v_present_days / v_total_days) * 100, 2);
ELSE
        SET p_attendance_percentage = 0;
END IF;
END$$
DELIMITER ;