-- ============================================================
-- CareerReady - Student Career Roadmap Planner
-- MySQL Schema + Seed Data
-- Target: XAMPP / MySQL, user "root", empty password
-- Matches util/DBConnection.java -> jdbc:mysql://localhost:3306/careerready_db
-- ============================================================

DROP DATABASE IF EXISTS careerready_db;
CREATE DATABASE careerready_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE careerready_db;

-- ------------------------------------------------------------
-- Module 1: User Management
-- ------------------------------------------------------------
CREATE TABLE users (
    user_id         INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(100),
    course          VARCHAR(100),
    faculty         VARCHAR(100),
    current_year    INT          DEFAULT 1,
    cgpa            DECIMAL(3,2) DEFAULT 0.00,
    career_interest VARCHAR(100),
    is_deleted      TINYINT      NOT NULL DEFAULT 0
);

-- ------------------------------------------------------------
-- Module 2: Career Track Management (predefined career profiles)
-- required_skills is a comma-separated list compared by the
-- Skill Gap Analyzer and Career Readiness Calculator.
-- ------------------------------------------------------------
CREATE TABLE career_profiles (
    profile_id      INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(100) NOT NULL,
    required_skills VARCHAR(255) NOT NULL,
    min_cgpa        DECIMAL(3,2) DEFAULT 2.50
);

-- ------------------------------------------------------------
-- Module 3: Skill Management (proficiency scale 1-5)
-- ------------------------------------------------------------
CREATE TABLE skills (
    skill_id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id           INT NOT NULL,
    skill_name        VARCHAR(100) NOT NULL,
    proficiency_level INT NOT NULL DEFAULT 1,   -- 1 Beginner .. 5 Expert
    is_deleted        TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_skill_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- ------------------------------------------------------------
-- Module 4: Experience Management (predefined experience types)
-- ------------------------------------------------------------
CREATE TABLE experiences (
    experience_id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id              INT NOT NULL,
    experience_type      VARCHAR(50)  NOT NULL DEFAULT 'Internship',
    title                VARCHAR(150) NOT NULL,
    company_organization VARCHAR(150),
    duration_months      INT NOT NULL DEFAULT 0,
    description          TEXT,
    is_deleted           TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_exp_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- ------------------------------------------------------------
-- Module 5: Certification Management
-- ------------------------------------------------------------
CREATE TABLE certifications (
    cert_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NOT NULL,
    cert_name  VARCHAR(150) NOT NULL,
    issue_date VARCHAR(20),
    is_deleted TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_cert_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- ------------------------------------------------------------
-- Module 6: Career Progression (milestones) is generated automatically by the
-- Career Progression Engine from the student's skills, experiences,
-- certifications and match score. No manual-milestone table is required.
-- ------------------------------------------------------------

-- ------------------------------------------------------------
-- Readiness history (feeds the JFreeChart readiness trend chart)
-- ------------------------------------------------------------
CREATE TABLE readiness_history (
    history_id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT NOT NULL,
    profile_id       INT NOT NULL,
    calculated_score DECIMAL(5,2) NOT NULL,
    recorded_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hist_user    FOREIGN KEY (user_id)    REFERENCES users(user_id),
    CONSTRAINT fk_hist_profile FOREIGN KEY (profile_id) REFERENCES career_profiles(profile_id)
);

-- ============================================================
-- Seed Data
-- ============================================================

-- Predefined career tracks (Module 2) - one per course offering
INSERT INTO career_profiles (title, required_skills, min_cgpa) VALUES
('Network Engineer',            'Linux,Networking,Cisco,TCP/IP',            2.50),
('Database Administrator',      'SQL,MySQL,Oracle Database,Database Design', 2.50),
('Interactive Media Developer', 'HTML,CSS,JavaScript,UI/UX Design',         2.50),
('Software Developer',          'Java,MySQL,Git,Spring Boot',               2.50),
('Game Developer',              'C#,Unity,C++,3D Modeling',                 2.50),
('Cloud Engineer',              'AWS,Docker,Kubernetes,Linux',              2.50);

-- Demo student account  (login: demo / demo123)
INSERT INTO users (username, password, full_name, email, course, faculty, current_year, cgpa, career_interest)
VALUES ('demo', 'demo123', 'Demo Student', 'demo@university.edu',
        'Computer Science (Software Development)', '', 3, 3.50, 'Software Developer');

-- Sample data for the demo user (user_id = 1)
INSERT INTO skills (user_id, skill_name, proficiency_level) VALUES
(1, 'Java',  4),
(1, 'MySQL', 3),
(1, 'Git',   2);

INSERT INTO experiences (user_id, experience_type, title, company_organization, duration_months, description) VALUES
(1, 'Internship',      'Software Engineer Intern', 'TechCorp Sdn Bhd', 3, 'Built REST APIs in Java.'),
(1, 'Academic Project','Final Year Project',       'University',       4, 'Career planning desktop app.');

INSERT INTO certifications (user_id, cert_name, issue_date) VALUES
(1, 'Oracle Java Certification', '2025-08');
