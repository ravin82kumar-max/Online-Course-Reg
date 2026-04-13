-- Database Schema for Online Course Registration System (PostgreSQL)

-- Note: To create the database, you may need to run this command first depending on your setup:
-- CREATE DATABASE online_course;
-- \c online_course;

-- Drop types if they exist to make the script re-runnable safely
DROP TYPE IF EXISTS user_role CASCADE;
DROP TYPE IF EXISTS course_status CASCADE;
DROP TYPE IF EXISTS enrollment_status CASCADE;
DROP TYPE IF EXISTS payment_status CASCADE;

-- Create Enums
CREATE TYPE user_role AS ENUM ('STUDENT', 'INSTRUCTOR', 'ADMIN');
CREATE TYPE course_status AS ENUM ('ACTIVE', 'INACTIVE', 'COMPLETED', 'ARCHIVED');
CREATE TYPE enrollment_status AS ENUM ('ACTIVE', 'COMPLETED', 'DROPPED', 'SUSPENDED');
CREATE TYPE payment_status AS ENUM ('PENDING', 'CONFIRMED', 'FAILED', 'REFUNDED', 'CANCELLED');

-- Users Table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(15),
    role user_role NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_email ON users(email);
CREATE INDEX idx_username ON users(username);
CREATE INDEX idx_role ON users(role);

-- Courses Table
CREATE TABLE courses (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    duration INT NOT NULL,
    instructor_id BIGINT NOT NULL REFERENCES users(id),
    max_students INT NOT NULL,
    enrolled_students INT DEFAULT 0,
    status course_status DEFAULT 'ACTIVE',
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_category ON courses(category);
CREATE INDEX idx_instructor_id ON courses(instructor_id);
CREATE INDEX idx_status ON courses(status);

-- Enrollments Table
CREATE TABLE enrollments (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES users(id),
    course_id BIGINT NOT NULL REFERENCES courses(id),
    status enrollment_status DEFAULT 'ACTIVE',
    completion_percentage DOUBLE PRECISION DEFAULT 0.0,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completion_date TIMESTAMP,
    certificate_earned BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (student_id, course_id)
);

CREATE INDEX idx_student_id ON enrollments(student_id);
CREATE INDEX idx_course_id ON enrollments(course_id);
CREATE INDEX idx_enr_status ON enrollments(status);

-- Payments Table
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES users(id),
    course_id BIGINT NOT NULL REFERENCES courses(id),
    amount DECIMAL(10, 2) NOT NULL,
    status payment_status NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    transaction_id VARCHAR(255) UNIQUE,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    confirmed_date TIMESTAMP,
    remarks TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pay_student_id ON payments(student_id);
CREATE INDEX idx_pay_course_id ON payments(course_id);
CREATE INDEX idx_pay_status ON payments(status);
CREATE INDEX idx_transaction_id ON payments(transaction_id);

-- Create trigger function for updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for each table to auto-update 'updated_at'
CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_courses_updated_at
    BEFORE UPDATE ON courses
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_enrollments_updated_at
    BEFORE UPDATE ON enrollments
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_payments_updated_at
    BEFORE UPDATE ON payments
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();


-- ==========================================
-- Insert Sample Data
-- ==========================================

-- 1. Insert Instructors and Admins
INSERT INTO users (id, email, password, first_name, last_name, username, role)
VALUES 
(1, 'instructor@example.com', '$2a$10$ZIvYlvkqJ5vVlB6K3UlQOuJplWJXJQmLhzl9l3N8X5Y7K1Z8X0mNm', 'John', 'Instructor', 'john_instructor', 'INSTRUCTOR'),
(2, 'admin@example.com', '$2a$10$ZIvYlvkqJ5vVlB6K3UlQOuJplWJXJQmLhzl9l3N8X5Y7K1Z8X0mNm', 'Admin', 'User', 'admin_super', 'ADMIN');

-- 2. Insert Students
INSERT INTO users (id, email, password, first_name, last_name, username, role)
VALUES 
(3, 'alice@example.com', '$2a$10$ZIvYlvkqJ5vVlB6K3UlQOuJplWJXJQmLhzl9l3N8X5Y7K1Z8X0mNm', 'Alice', 'Student', 'alice_student', 'STUDENT'),
(4, 'bob@example.com', '$2a$10$ZIvYlvkqJ5vVlB6K3UlQOuJplWJXJQmLhzl9l3N8X5Y7K1Z8X0mNm', 'Bob', 'Learner', 'bob_learner', 'STUDENT');

-- Adjust the sequence so future inserts don't collide
SELECT setval(pg_get_serial_sequence('users', 'id'), coalesce(max(id),0) + 1, false) FROM users;

-- 3. Insert Courses
INSERT INTO courses (id, title, description, category, price, duration, instructor_id, max_students, start_date, end_date)
VALUES 
(1, 'Java Programming Basics', 'Learn the fundamentals of Java programming including OOP concepts, exception handling, and more.', 'Programming', 99.99, 40, 1, 50, '2026-03-10 00:00:00', '2026-05-10 00:00:00'),
(2, 'Web Development with Spring Boot', 'Master REST APIs and web development using Spring Boot framework.', 'Web Development', 129.99, 50, 1, 40, '2026-03-15 00:00:00', '2026-06-15 00:00:00'),
(3, 'Database Design with PostgreSQL', 'Learn relational database design, SQL queries, and PostgreSQL optimization.', 'Databases', 89.99, 35, 1, 45, '2026-04-01 00:00:00', '2026-05-20 00:00:00');

SELECT setval(pg_get_serial_sequence('courses', 'id'), coalesce(max(id),0) + 1, false) FROM courses;

-- 4. Insert Enrollments
INSERT INTO enrollments (student_id, course_id, status, completion_percentage, enrollment_date)
VALUES 
(3, 1, 'ACTIVE', 15.5, CURRENT_TIMESTAMP),
(3, 2, 'ACTIVE', 0.0, CURRENT_TIMESTAMP),
(4, 1, 'COMPLETED', 100.0, CURRENT_TIMESTAMP - INTERVAL '30 days');

-- 5. Insert Payments
INSERT INTO payments (student_id, course_id, amount, status, payment_method, transaction_id, payment_date)
VALUES
(3, 1, 99.99, 'CONFIRMED', 'CREDIT_CARD', 'TXN_123456789', CURRENT_TIMESTAMP),
(3, 2, 129.99, 'PENDING', 'PAYPAL', 'TXN_987654321', CURRENT_TIMESTAMP),
(4, 1, 99.99, 'CONFIRMED', 'CREDIT_CARD', 'TXN_555555555', CURRENT_TIMESTAMP - INTERVAL '30 days');
