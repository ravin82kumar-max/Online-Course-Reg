-- Database Schema for Online Course Registration System

CREATE DATABASE IF NOT EXISTS course_registration_db;
USE course_registration_db;

-- Users Table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(15),
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_username (username),
    INDEX idx_role (role)
);

-- Courses Table
CREATE TABLE courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description LONGTEXT NOT NULL,
    category VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    duration INT NOT NULL,
    instructor_id BIGINT NOT NULL,
    max_students INT NOT NULL,
    enrolled_students INT DEFAULT 0,
    status ENUM('ACTIVE', 'INACTIVE', 'COMPLETED', 'ARCHIVED') DEFAULT 'ACTIVE',
    start_date DATETIME NOT NULL,
    end_date DATETIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (instructor_id) REFERENCES users(id),
    INDEX idx_category (category),
    INDEX idx_instructor_id (instructor_id),
    INDEX idx_status (status)
);

-- Enrollments Table
CREATE TABLE enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    status ENUM('ACTIVE', 'COMPLETED', 'DROPPED', 'SUSPENDED') DEFAULT 'ACTIVE',
    completion_percentage DOUBLE DEFAULT 0.0,
    enrollment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    completion_date DATETIME,
    certificate_earned BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id),
    UNIQUE KEY unique_enrollment (student_id, course_id),
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    INDEX idx_status (status)
);

-- Payments Table
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'FAILED', 'REFUNDED', 'CANCELLED') NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    transaction_id VARCHAR(255) UNIQUE,
    payment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    confirmed_date DATETIME,
    remarks LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id),
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    INDEX idx_status (status),
    INDEX idx_transaction_id (transaction_id)
);

-- Sample Data
INSERT INTO users (email, password, first_name, last_name, username, role)
VALUES (
    'instructor@example.com',
    '$2a$10$ZIvYlvkqJ5vVlB6K3UlQOuJplWJXJQmLhzl9l3N8X5Y7K1Z8X0mNm',
    'John',
    'Instructor',
    'john_instructor',
    'INSTRUCTOR'
);

SET @instructor_id = LAST_INSERT_ID();

INSERT INTO courses (title, description, category, price, duration, instructor_id, max_students, start_date, end_date)
VALUES (
    'Java Programming Basics',
    'Learn the fundamentals of Java programming including OOP concepts, exception handling, and more.',
    'Programming',
    99.99,
    40,
    @instructor_id,
    50,
    '2026-03-10',
    '2026-05-10'
);

INSERT INTO courses (title, description, category, price, duration, instructor_id, max_students, start_date, end_date)
VALUES (
    'Web Development with Spring Boot',
    'Master REST APIs and web development using Spring Boot framework.',
    'Web Development',
    129.99,
    50,
    @instructor_id,
    40,
    '2026-03-15',
    '2026-06-15'
);

INSERT INTO courses (title, description, category, price, duration, instructor_id, max_students, start_date, end_date)
VALUES (
    'Database Design with MySQL',
    'Learn relational database design, SQL queries, and MySQL optimization.',
    'Databases',
    89.99,
    35,
    @instructor_id,
    45,
    '2026-04-01',
    '2026-05-20'
);
