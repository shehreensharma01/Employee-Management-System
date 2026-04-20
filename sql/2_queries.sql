-- =====================================================================
--  FILE 2 : ALL QUERIES (run anytime after setup)
-- =====================================================================
--  Run this file to view reports, analytics & data
--  Highlight any single query and press Ctrl+Shift+Enter to run it
--  Or run the entire file to see all results at once
-- =====================================================================

USE employee_management_system;


-- =====================================================
--  1. DASHBOARD OVERVIEW
-- =====================================================

-- Total active employees
SELECT COUNT(*) AS total_active_employees
FROM employee WHERE status = 'Active';

-- Total employees by status
SELECT status, COUNT(*) AS count
FROM employee GROUP BY status;

-- Employees per department
SELECT d.name AS department, COUNT(e.id) AS employee_count
FROM department d
LEFT JOIN employee e ON d.id = e.department_id AND e.status = 'Active'
GROUP BY d.name
ORDER BY employee_count DESC;

-- Pending leave requests count
SELECT COUNT(*) AS pending_leaves
FROM leave_request WHERE status = 'Pending';

-- Monthly payroll summary
SELECT pay_month,
       COUNT(*)        AS records,
       SUM(net_salary) AS total_payroll,
       SUM(CASE WHEN status = 'Paid'    THEN net_salary ELSE 0 END) AS paid,
       SUM(CASE WHEN status = 'Pending' THEN net_salary ELSE 0 END) AS pending
FROM salary
GROUP BY pay_month
ORDER BY pay_month DESC;


-- =====================================================
--  2. EMPLOYEE REPORTS
-- =====================================================

-- View all employees with department
SELECT e.id, e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS full_name,
       e.email, e.phone, e.gender,
       d.name AS department, e.designation,
       e.date_of_joining, e.status
FROM employee e
LEFT JOIN department d ON e.department_id = d.id
ORDER BY e.first_name;

-- Search employee (replace 'search_term' with keyword)
SELECT e.*, d.name AS department
FROM employee e
LEFT JOIN department d ON e.department_id = d.id
WHERE e.emp_code    LIKE '%search_term%'
   OR e.first_name  LIKE '%search_term%'
   OR e.last_name   LIKE '%search_term%'
   OR e.email       LIKE '%search_term%';

-- Employees who joined this year
SELECT emp_code, CONCAT(first_name, ' ', last_name) AS name,
       date_of_joining, designation
FROM employee
WHERE YEAR(date_of_joining) = YEAR(CURDATE())
ORDER BY date_of_joining DESC;

-- Employee count by gender
SELECT gender, COUNT(*) AS count
FROM employee WHERE status = 'Active'
GROUP BY gender;

-- Employees with upcoming birthdays (next 30 days)
SELECT emp_code, CONCAT(first_name, ' ', last_name) AS name,
       date_of_birth,
       TIMESTAMPDIFF(YEAR, date_of_birth, CURDATE()) AS age
FROM employee
WHERE status = 'Active'
  AND DAYOFYEAR(date_of_birth)
      BETWEEN DAYOFYEAR(CURDATE()) AND DAYOFYEAR(CURDATE()) + 30
ORDER BY DAYOFYEAR(date_of_birth);

-- Employee tenure report
SELECT e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       d.name AS department, e.date_of_joining,
       TIMESTAMPDIFF(YEAR, e.date_of_joining, CURDATE())       AS years,
       TIMESTAMPDIFF(MONTH, e.date_of_joining, CURDATE()) % 12 AS months
FROM employee e
LEFT JOIN department d ON e.department_id = d.id
WHERE e.status = 'Active'
ORDER BY e.date_of_joining;

-- Department-wise headcount
SELECT d.name AS department,
       SUM(CASE WHEN e.status = 'Active'     THEN 1 ELSE 0 END) AS `active`,
       SUM(CASE WHEN e.status = 'Inactive'   THEN 1 ELSE 0 END) AS `inactive`,
       SUM(CASE WHEN e.status = 'Terminated' THEN 1 ELSE 0 END) AS `terminated`,
       COUNT(e.id) AS total
FROM department d
LEFT JOIN employee e ON d.id = e.department_id
GROUP BY d.name;


-- =====================================================
--  3. LEAVE MANAGEMENT
-- =====================================================

-- All leave requests
SELECT lr.id, e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       lt.name AS leave_type,
       lr.start_date, lr.end_date, lr.total_days,
       lr.reason, lr.status, lr.applied_on
FROM leave_request lr
JOIN employee e    ON lr.employee_id   = e.id
JOIN leave_type lt ON lr.leave_type_id = lt.id
ORDER BY lr.applied_on DESC;

-- Pending leaves (need admin action)
SELECT lr.id, e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       lt.name AS leave_type,
       lr.start_date, lr.end_date, lr.total_days,
       lr.reason, lr.applied_on
FROM leave_request lr
JOIN employee e    ON lr.employee_id   = e.id
JOIN leave_type lt ON lr.leave_type_id = lt.id
WHERE lr.status = 'Pending'
ORDER BY lr.applied_on;

-- Leave balance for all employees (current year)
SELECT e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       lt.name AS leave_type,
       lt.max_days_per_year AS allowed,
       COALESCE(SUM(CASE WHEN lr.status = 'Approved' THEN lr.total_days ELSE 0 END), 0) AS taken,
       lt.max_days_per_year
         - COALESCE(SUM(CASE WHEN lr.status = 'Approved' THEN lr.total_days ELSE 0 END), 0) AS remaining
FROM employee e
CROSS JOIN leave_type lt
LEFT JOIN leave_request lr
       ON e.id  = lr.employee_id
      AND lt.id = lr.leave_type_id
      AND YEAR(lr.start_date) = YEAR(CURDATE())
WHERE e.status = 'Active'
GROUP BY e.id, lt.id
ORDER BY e.first_name, lt.name;

-- Sick leave report
SELECT e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       d.name AS department,
       lr.start_date, lr.end_date, lr.total_days,
       lr.reason, lr.status
FROM leave_request lr
JOIN employee e    ON lr.employee_id   = e.id
JOIN leave_type lt ON lr.leave_type_id = lt.id
LEFT JOIN department d ON e.department_id = d.id
WHERE lt.name = 'Sick Leave'
ORDER BY lr.start_date DESC;

-- Employees who exceeded sick leave quota
SELECT e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       lt.max_days_per_year AS allowed,
       SUM(lr.total_days) AS taken,
       SUM(lr.total_days) - lt.max_days_per_year AS exceeded_by
FROM leave_request lr
JOIN employee e    ON lr.employee_id   = e.id
JOIN leave_type lt ON lr.leave_type_id = lt.id
WHERE lt.name = 'Sick Leave' AND lr.status = 'Approved'
  AND YEAR(lr.start_date) = YEAR(CURDATE())
GROUP BY e.id, lt.max_days_per_year
HAVING taken > lt.max_days_per_year;

-- Employees currently on leave today
SELECT e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       lt.name AS leave_type,
       lr.start_date, lr.end_date
FROM leave_request lr
JOIN employee e    ON lr.employee_id   = e.id
JOIN leave_type lt ON lr.leave_type_id = lt.id
WHERE lr.status = 'Approved'
  AND CURDATE() BETWEEN lr.start_date AND lr.end_date;

-- Leave utilization rate by type
SELECT lt.name AS leave_type, lt.max_days_per_year,
       COUNT(DISTINCT lr.employee_id) AS employees_applied,
       COALESCE(SUM(lr.total_days), 0) AS total_days_requested,
       COALESCE(SUM(CASE WHEN lr.status = 'Approved' THEN lr.total_days ELSE 0 END), 0) AS days_approved,
       COALESCE(SUM(CASE WHEN lr.status = 'Rejected' THEN lr.total_days ELSE 0 END), 0) AS days_rejected
FROM leave_type lt
LEFT JOIN leave_request lr ON lt.id = lr.leave_type_id
      AND YEAR(lr.start_date) = YEAR(CURDATE())
GROUP BY lt.id;


-- =====================================================
--  4. SALARY / PAYROLL
-- =====================================================

-- All salary records
SELECT s.id, e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       s.pay_month, s.basic_salary, s.hra, s.da,
       s.medical_allowance  AS medical,
       s.travel_allowance   AS travel,
       (s.basic_salary + s.hra + s.da + s.medical_allowance + s.travel_allowance) AS gross,
       s.pf_deduction       AS pf,
       s.tax_deduction      AS tax,
       s.other_deductions   AS other,
       s.net_salary, s.status
FROM salary s
JOIN employee e ON s.employee_id = e.id
ORDER BY s.pay_month DESC, e.first_name;

-- Payslip for a specific employee (change EMP0001)
SELECT e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       d.name AS department, e.designation,
       s.pay_month, s.basic_salary, s.hra, s.da,
       s.medical_allowance, s.travel_allowance,
       s.pf_deduction, s.tax_deduction, s.other_deductions,
       s.net_salary, s.status
FROM salary s
JOIN employee e ON s.employee_id = e.id
LEFT JOIN department d ON e.department_id = d.id
WHERE e.emp_code = 'EMP0001'
ORDER BY s.pay_month DESC;

-- Pending salary payments
SELECT e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       s.pay_month, s.net_salary
FROM salary s
JOIN employee e ON s.employee_id = e.id
WHERE s.status = 'Pending'
ORDER BY s.pay_month, e.first_name;

-- Average salary by department
SELECT d.name AS department,
       COUNT(DISTINCT s.employee_id) AS employees,
       ROUND(AVG(s.net_salary), 2)  AS avg_salary,
       MIN(s.net_salary)            AS min_salary,
       MAX(s.net_salary)            AS max_salary
FROM salary s
JOIN employee e ON s.employee_id = e.id
LEFT JOIN department d ON e.department_id = d.id
WHERE s.pay_month = (SELECT MAX(pay_month) FROM salary)
GROUP BY d.name;

-- Top 5 highest paid employees (latest month)
SELECT e.emp_code,
       CONCAT(e.first_name, ' ', e.last_name) AS employee,
       d.name AS department, s.net_salary
FROM salary s
JOIN employee e ON s.employee_id = e.id
LEFT JOIN department d ON e.department_id = d.id
WHERE s.pay_month = (SELECT MAX(pay_month) FROM salary)
ORDER BY s.net_salary DESC
LIMIT 5;


-- =====================================================
--  5. ADMIN & CONFIG
-- =====================================================

-- View all admins
SELECT id, username, full_name, created_at FROM admin;

-- All leave types
SELECT * FROM leave_type;

-- All departments
SELECT * FROM department;
