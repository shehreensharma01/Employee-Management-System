-- =====================================================================
--  FILE 1 : DATABASE SETUP
-- =====================================================================
--  Run this FIRST (one time only) to create the database, tables & data
--  Connection : localhost:3306 | User: root | Password: (empty)
--  How to run : Open in Workbench > Ctrl+Shift+Enter
-- =====================================================================


-- =========================
--  CREATE DATABASE
-- =========================

CREATE DATABASE IF NOT EXISTS employee_management_system;
USE employee_management_system;


-- =========================
--  CREATE TABLES
-- =========================

CREATE TABLE IF NOT EXISTS admin (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password        VARCHAR(100) NOT NULL,
    full_name       VARCHAR(100) NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS department (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    description     VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS employee (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    emp_code        VARCHAR(20)  NOT NULL UNIQUE,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    gender          ENUM('Male','Female','Other') NOT NULL,
    date_of_birth   DATE,
    address         VARCHAR(255),
    department_id   INT,
    designation     VARCHAR(100),
    date_of_joining DATE NOT NULL,
    status          ENUM('Active','Inactive','Terminated') DEFAULT 'Active',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES department(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS salary (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    employee_id       INT NOT NULL,
    basic_salary      DECIMAL(12,2) NOT NULL,
    hra               DECIMAL(12,2) DEFAULT 0,
    da                DECIMAL(12,2) DEFAULT 0,
    medical_allowance DECIMAL(12,2) DEFAULT 0,
    travel_allowance  DECIMAL(12,2) DEFAULT 0,
    pf_deduction      DECIMAL(12,2) DEFAULT 0,
    tax_deduction     DECIMAL(12,2) DEFAULT 0,
    other_deductions  DECIMAL(12,2) DEFAULT 0,
    net_salary        DECIMAL(12,2) GENERATED ALWAYS AS (
                          basic_salary + hra + da + medical_allowance + travel_allowance
                          - pf_deduction - tax_deduction - other_deductions
                      ) STORED,
    pay_month         VARCHAR(7) NOT NULL,
    pay_date          DATE,
    status            ENUM('Pending','Paid') DEFAULT 'Pending',
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employee(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS leave_type (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(50) NOT NULL UNIQUE,
    max_days_per_year INT NOT NULL DEFAULT 12,
    description       VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS leave_request (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    employee_id     INT NOT NULL,
    leave_type_id   INT NOT NULL,
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    total_days      INT  NOT NULL,
    reason          VARCHAR(500),
    status          ENUM('Pending','Approved','Rejected') DEFAULT 'Pending',
    applied_on      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_on     TIMESTAMP NULL,
    reviewed_by     INT,
    FOREIGN KEY (employee_id)  REFERENCES employee(id)   ON DELETE CASCADE,
    FOREIGN KEY (leave_type_id) REFERENCES leave_type(id),
    FOREIGN KEY (reviewed_by)  REFERENCES admin(id)
);


-- =========================
--  INSERT DEFAULT DATA
-- =========================

INSERT IGNORE INTO admin (username, password, full_name)
VALUES ('admin', 'admin123', 'System Administrator');

INSERT IGNORE INTO department (name, description) VALUES
    ('Human Resources', 'HR and personnel management'),
    ('Engineering',     'Software development and engineering'),
    ('Finance',         'Financial operations and accounting'),
    ('Marketing',       'Marketing and business development'),
    ('Operations',      'Day-to-day business operations');

INSERT IGNORE INTO leave_type (name, max_days_per_year, description) VALUES
    ('Sick Leave',      12,  'Leave for medical reasons'),
    ('Casual Leave',    10,  'Leave for personal reasons'),
    ('Earned Leave',    15,  'Accumulated paid leave'),
    ('Maternity Leave', 180, 'Leave for maternity'),
    ('Paternity Leave', 15,  'Leave for paternity'),
    ('Unpaid Leave',    30,  'Leave without pay');


-- =========================
--  INSERT SAMPLE EMPLOYEES
-- =========================

INSERT IGNORE INTO employee (emp_code, first_name, last_name, email, phone, gender, date_of_birth, address, department_id, designation, date_of_joining) VALUES
    ('EMP0001', 'Rahul',   'Sharma',   'rahul.sharma@company.com',   '9876543210', 'Male',   '1995-03-15', 'Mumbai, Maharashtra',     2, 'Software Engineer',    '2023-06-01'),
    ('EMP0002', 'Priya',   'Patel',    'priya.patel@company.com',    '9876543211', 'Female', '1993-07-22', 'Pune, Maharashtra',        1, 'HR Manager',           '2022-01-15'),
    ('EMP0003', 'Amit',    'Singh',    'amit.singh@company.com',     '9876543212', 'Male',   '1990-11-10', 'Delhi, NCR',               3, 'Finance Analyst',      '2021-09-20'),
    ('EMP0004', 'Sneha',   'Gupta',    'sneha.gupta@company.com',    '9876543213', 'Female', '1997-01-28', 'Bangalore, Karnataka',     2, 'Junior Developer',     '2024-03-10'),
    ('EMP0005', 'Vikram',  'Reddy',    'vikram.reddy@company.com',   '9876543214', 'Male',   '1992-05-05', 'Hyderabad, Telangana',     4, 'Marketing Lead',       '2020-11-01');


-- =========================
--  INSERT SAMPLE SALARIES
-- =========================

INSERT INTO salary (employee_id, basic_salary, hra, da, medical_allowance, travel_allowance, pf_deduction, tax_deduction, other_deductions, pay_month, pay_date, status) VALUES
    (1, 50000, 20000, 5000, 3000, 2000, 6000, 4000, 500, '2026-03', '2026-03-28', 'Paid'),
    (2, 60000, 24000, 6000, 3000, 2500, 7200, 5000, 500, '2026-03', '2026-03-28', 'Paid'),
    (3, 55000, 22000, 5500, 3000, 2000, 6600, 4500, 500, '2026-03', '2026-03-28', 'Paid'),
    (4, 35000, 14000, 3500, 2000, 1500, 4200, 2500, 300, '2026-03', '2026-03-28', 'Paid'),
    (5, 65000, 26000, 6500, 3000, 3000, 7800, 6000, 500, '2026-03', '2026-03-28', 'Paid'),
    (1, 50000, 20000, 5000, 3000, 2000, 6000, 4000, 500, '2026-04', NULL, 'Pending'),
    (2, 60000, 24000, 6000, 3000, 2500, 7200, 5000, 500, '2026-04', NULL, 'Pending'),
    (3, 55000, 22000, 5500, 3000, 2000, 6600, 4500, 500, '2026-04', NULL, 'Pending'),
    (4, 35000, 14000, 3500, 2000, 1500, 4200, 2500, 300, '2026-04', NULL, 'Pending'),
    (5, 65000, 26000, 6500, 3000, 3000, 7800, 6000, 500, '2026-04', NULL, 'Pending');


-- =========================
--  INSERT SAMPLE LEAVES
-- =========================

INSERT INTO leave_request (employee_id, leave_type_id, start_date, end_date, total_days, reason, status) VALUES
    (1, 1, '2026-04-10', '2026-04-12', 3, 'Fever and cold',             'Approved'),
    (2, 2, '2026-04-15', '2026-04-16', 2, 'Family function',            'Approved'),
    (3, 1, '2026-04-18', '2026-04-20', 3, 'Medical checkup',            'Pending'),
    (4, 3, '2026-05-01', '2026-05-05', 5, 'Vacation',                   'Pending'),
    (5, 1, '2026-03-20', '2026-03-22', 3, 'Back pain',                  'Approved'),
    (1, 2, '2026-05-10', '2026-05-11', 2, 'Personal work',              'Pending');


-- =========================
--  VERIFY SETUP
-- =========================

SELECT '>>> Setup complete! Tables created:' AS status;
SHOW TABLES;
SELECT CONCAT(COUNT(*), ' employees loaded') AS status FROM employee;
SELECT CONCAT(COUNT(*), ' salary records loaded') AS status FROM salary;
SELECT CONCAT(COUNT(*), ' leave requests loaded') AS status FROM leave_request;
