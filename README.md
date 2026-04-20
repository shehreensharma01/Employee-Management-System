# Employee Management System

A desktop HR management application built with **Java Swing** (frontend) and **MySQL** (backend). Designed for administrators to manage employees, leaves, and salaries.

---

## Features

- **Admin Login** - Secure login for HR administrators
- **Dashboard** - Overview with key statistics (total employees, pending leaves, departments)
- **Employee Management** - Add, view, update, delete employee records with search
- **Leave Management** - Apply for leaves, approve/reject requests, view leave balances by type (Sick, Casual, Earned, etc.)
- **Salary Management** - Process payroll with full breakdown (Basic, HRA, DA, allowances, deductions), mark as paid, view payslips

---

## Prerequisites

1. **Java JDK 8+** installed and `JAVA_HOME` set
2. **MySQL Server 5.7+** installed and running
3. **MySQL Connector/J** (JDBC driver) - download from https://dev.mysql.com/downloads/connector/j/
   - Place the `.jar` file in the `lib/` folder

---

## Setup Instructions

### 1. Database Setup

Open MySQL client or MySQL Workbench and run the SQL script:

```sql
source sql/setup.sql
```

Or copy-paste the contents of `sql/setup.sql` into your MySQL client.

This creates the `employee_management_system` database with all required tables and default data.

### 2. Configure Database Connection

Edit `src/util/DBConnection.java` and update the connection details if needed:

```java
private static final String URL = "jdbc:mysql://localhost:3306/employee_management_system";
private static final String USER = "root";
private static final String PASSWORD = "";  // Set your MySQL password here
```

### 3. Download MySQL JDBC Driver

Download the MySQL Connector/J JAR from:
https://dev.mysql.com/downloads/connector/j/

Place the file (e.g., `mysql-connector-j-8.x.x.jar`) in the `lib/` folder.

### 4. Compile

```bash
javac -cp "lib/*" -d out src/Main.java src/util/*.java src/model/*.java src/dao/*.java src/ui/*.java
```

### 5. Run

```bash
java -cp "out;lib/*" Main
```

On macOS/Linux use `:` instead of `;`:
```bash
java -cp "out:lib/*" Main
```

---

## Default Login Credentials

| Username | Password  |
|----------|-----------|
| admin    | admin123  |

---

## Project Structure

```
Employee Management System/
├── src/
│   ├── Main.java                 # Application entry point
│   ├── model/                    # Data model classes
│   │   ├── Employee.java
│   │   ├── Department.java
│   │   ├── Salary.java
│   │   ├── LeaveRequest.java
│   │   └── LeaveType.java
│   ├── dao/                      # Database access objects
│   │   ├── AdminDAO.java
│   │   ├── EmployeeDAO.java
│   │   ├── DepartmentDAO.java
│   │   ├── SalaryDAO.java
│   │   └── LeaveDAO.java
│   ├── ui/                       # Swing UI components
│   │   ├── LoginFrame.java
│   │   ├── DashboardFrame.java
│   │   ├── EmployeePanel.java
│   │   ├── LeavePanel.java
│   │   └── SalaryPanel.java
│   └── util/
│       └── DBConnection.java     # Database connection utility
├── sql/
│   └── setup.sql                 # Database creation script
├── lib/                          # Place JDBC driver JAR here
└── README.md
```

---

## Leave Types (Pre-configured)

| Leave Type       | Max Days/Year |
|-----------------|---------------|
| Sick Leave       | 12            |
| Casual Leave     | 10            |
| Earned Leave     | 15            |
| Maternity Leave  | 180           |
| Paternity Leave  | 15            |
| Unpaid Leave     | 30            |

---

## Departments (Pre-configured)

- Human Resources
- Engineering
- Finance
- Marketing
- Operations
