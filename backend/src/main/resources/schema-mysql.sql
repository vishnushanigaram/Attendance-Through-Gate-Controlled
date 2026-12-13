-- Reference DDL for MySQL 8 (Hibernate ddl-auto: update also manages schema)
CREATE DATABASE IF NOT EXISTS campus_attendance_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campus_attendance_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS classes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_code VARCHAR(30) NOT NULL,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(80) NOT NULL,
    semester INT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_classes_code UNIQUE (class_code)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    student_code VARCHAR(30) NOT NULL,
    department VARCHAR(80) NOT NULL,
    semester INT NOT NULL,
    phone VARCHAR(20),
    campus_status VARCHAR(20) NOT NULL DEFAULT 'OUTSIDE',
    last_gate_activity_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_students_user UNIQUE (user_id),
    CONSTRAINT uk_students_code UNIQUE (student_code),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_students_campus_status (campus_status),
    INDEX idx_students_dept_sem (department, semester)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS faculty (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    faculty_code VARCHAR(30) NOT NULL,
    department VARCHAR(80) NOT NULL,
    designation VARCHAR(80) NOT NULL,
    phone VARCHAR(20),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_faculty_user UNIQUE (user_id),
    CONSTRAINT uk_faculty_code UNIQUE (faculty_code),
    CONSTRAINT fk_faculty_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    class_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_subjects_code UNIQUE (subject_code),
    CONSTRAINT fk_subjects_class FOREIGN KEY (class_id) REFERENCES classes (id),
    INDEX idx_subjects_class (class_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS class_students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    enrolled_at DATETIME NOT NULL,
    CONSTRAINT uk_class_students_pair UNIQUE (class_id, student_id),
    CONSTRAINT fk_class_students_class FOREIGN KEY (class_id) REFERENCES classes (id),
    CONSTRAINT fk_class_students_student FOREIGN KEY (student_id) REFERENCES students (id),
    INDEX idx_class_students_student (student_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS faculty_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    faculty_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_faculty_assignment UNIQUE (faculty_id, class_id, subject_id),
    CONSTRAINT fk_fa_faculty FOREIGN KEY (faculty_id) REFERENCES faculty (id),
    CONSTRAINT fk_fa_class FOREIGN KEY (class_id) REFERENCES classes (id),
    CONSTRAINT fk_fa_subject FOREIGN KEY (subject_id) REFERENCES subjects (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS campus_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    entry_time DATETIME NOT NULL,
    exit_time DATETIME NULL,
    entry_admin_id BIGINT NOT NULL,
    exit_admin_id BIGINT NULL,
    remarks VARCHAR(255),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_campus_logs_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_campus_logs_entry_admin FOREIGN KEY (entry_admin_id) REFERENCES users (id),
    CONSTRAINT fk_campus_logs_exit_admin FOREIGN KEY (exit_admin_id) REFERENCES users (id),
    INDEX idx_campus_logs_student_exit (student_id, exit_time),
    INDEX idx_campus_logs_entry_time (entry_time),
    INDEX idx_campus_logs_exit_time (exit_time)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attendance_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    faculty_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    session_date DATE NOT NULL,
    session_slot INT NOT NULL DEFAULT 1,
    duration_hours DECIMAL(4,2) NOT NULL DEFAULT 1.00,
    topic VARCHAR(200),
    submitted_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    last_corrected_by BIGINT NULL,
    correction_reason VARCHAR(255),
    CONSTRAINT uk_attendance_session_slot UNIQUE (class_id, subject_id, session_date, session_slot),
    CONSTRAINT fk_as_faculty FOREIGN KEY (faculty_id) REFERENCES faculty (id),
    CONSTRAINT fk_as_class FOREIGN KEY (class_id) REFERENCES classes (id),
    CONSTRAINT fk_as_subject FOREIGN KEY (subject_id) REFERENCES subjects (id),
    CONSTRAINT fk_as_corrected_by FOREIGN KEY (last_corrected_by) REFERENCES users (id),
    INDEX idx_as_faculty_date (faculty_id, session_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attendance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    campus_status_at_marking VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_attendance_record_pair UNIQUE (session_id, student_id),
    CONSTRAINT fk_ar_session FOREIGN KEY (session_id) REFERENCES attendance_sessions (id),
    CONSTRAINT fk_ar_student FOREIGN KEY (student_id) REFERENCES students (id),
    INDEX idx_ar_student (student_id)
) ENGINE=InnoDB;
