-- =====================================================================
-- Employee Payroll Management System - MySQL Schema
-- Run this file once before starting the Java application.
--   mysql -u root -p < schema.sql
-- =====================================================================

DROP DATABASE IF EXISTS payroll_db;
CREATE DATABASE payroll_db;
USE payroll_db;

-- ---------------------------------------------------------------------
-- Admin table (for login system)
-- ---------------------------------------------------------------------
CREATE TABLE admin (
    admin_id   INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(100) NOT NULL
);

INSERT INTO admin (username, password) VALUES ('admin', 'admin123');

-- ---------------------------------------------------------------------
-- Department table
-- ---------------------------------------------------------------------
CREATE TABLE department (
    dept_id    INT AUTO_INCREMENT PRIMARY KEY,
    dept_name  VARCHAR(60) NOT NULL UNIQUE
);

INSERT INTO department (dept_name) VALUES
    ('Human Resources'),
    ('Engineering'),
    ('Finance'),
    ('Sales'),
    ('Operations');

-- ---------------------------------------------------------------------
-- Employee table
-- ---------------------------------------------------------------------
CREATE TABLE employee (
    emp_id      INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL,
    email       VARCHAR(100) UNIQUE,
    phone       VARCHAR(15),
    designation VARCHAR(60),
    dept_id     INT,
    basic_salary DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    join_date   DATE,
    FOREIGN KEY (dept_id) REFERENCES department(dept_id) ON DELETE SET NULL
);

-- ---------------------------------------------------------------------
-- Salary table (computed monthly salary records)
-- ---------------------------------------------------------------------
CREATE TABLE salary (
    salary_id   INT AUTO_INCREMENT PRIMARY KEY,
    emp_id      INT NOT NULL,
    month_year  VARCHAR(10) NOT NULL,           -- e.g. '2026-04'
    basic       DECIMAL(10,2) NOT NULL,
    allowances  DECIMAL(10,2) DEFAULT 0.00,
    deductions  DECIMAL(10,2) DEFAULT 0.00,
    bonus       DECIMAL(10,2) DEFAULT 0.00,
    net_salary  DECIMAL(10,2) NOT NULL,
    generated_on DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (emp_id) REFERENCES employee(emp_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Attendance table
-- ---------------------------------------------------------------------
CREATE TABLE attendance (
    att_id    INT AUTO_INCREMENT PRIMARY KEY,
    emp_id    INT NOT NULL,
    att_date  DATE NOT NULL,
    status    ENUM('PRESENT','ABSENT','LEAVE') NOT NULL,
    UNIQUE KEY uniq_emp_date (emp_id, att_date),
    FOREIGN KEY (emp_id) REFERENCES employee(emp_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Sample employees
-- ---------------------------------------------------------------------
INSERT INTO employee (name, email, phone, designation, dept_id, basic_salary, join_date) VALUES
    ('Aarav Sharma',  'aarav@company.com',  '9876500001', 'Software Engineer', 2, 55000, '2023-06-15'),
    ('Diya Patel',    'diya@company.com',   '9876500002', 'HR Manager',        1, 65000, '2022-01-10'),
    ('Rohan Mehta',   'rohan@company.com',  '9876500003', 'Accountant',        3, 48000, '2024-03-22'),
    ('Isha Verma',    'isha@company.com',   '9876500004', 'Sales Executive',   4, 40000, '2024-09-01'),
    ('Kabir Singh',   'kabir@company.com',  '9876500005', 'Senior Engineer',   2, 85000, '2021-11-05');
