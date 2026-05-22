-- ═══════════════════════════════════════════════════
--  EduGrade — MySQL Database Schema
--  Run this manually if you prefer manual setup over
--  Spring's auto DDL (spring.jpa.hibernate.ddl-auto)
-- ═══════════════════════════════════════════════════

CREATE DATABASE IF NOT EXISTS edugrade_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE edugrade_db;

-- ── Users ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(255)  NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,         -- BCrypt hash
    role        ENUM('ADMIN','STUDENT') NOT NULL DEFAULT 'STUDENT',
    created_at  DATETIME      DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role  (role)
);

-- ── Student Profiles ─────────────────────────────────
CREATE TABLE IF NOT EXISTS student_profiles (
    id          BIGINT PRIMARY KEY,             -- Same as users.id
    class_name  VARCHAR(20),                    -- e.g. "10-A"
    CONSTRAINT fk_profile_user
        FOREIGN KEY (id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- ── Subjects ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subjects (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE,
    code  VARCHAR(20)  UNIQUE,                  -- e.g. "MATH101"
    INDEX idx_subjects_code (code)
);

-- ── Marks ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS marks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id  BIGINT  NOT NULL,
    subject_id  BIGINT  NOT NULL,
    marks       INT     NOT NULL CHECK (marks BETWEEN 0 AND 100),
    entered_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_subject (student_id, subject_id),
    CONSTRAINT fk_marks_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_marks_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(id)
        ON DELETE CASCADE,
    INDEX idx_marks_student (student_id),
    INDEX idx_marks_subject (subject_id)
);

-- ── Sample Data (optional — Spring's DataSeeder also does this) ──
-- Uncomment below to load manually:

/*
INSERT INTO users (name, email, password, role) VALUES
  ('Admin User',    'admin@school.edu', '$2a$12$HASH_HERE', 'ADMIN'),
  ('Alice Johnson', 'alice@school.edu', '$2a$12$HASH_HERE', 'STUDENT');

INSERT INTO student_profiles (id, class_name) VALUES (2, '10-A');

INSERT INTO subjects (name, code) VALUES
  ('Mathematics',     'MATH101'),
  ('Physics',         'PHY101'),
  ('Chemistry',       'CHEM101'),
  ('English',         'ENG101'),
  ('Computer Science','CS101');

INSERT INTO marks (student_id, subject_id, marks) VALUES
  (2,1,92),(2,2,85),(2,3,78),(2,4,90),(2,5,95);
*/
