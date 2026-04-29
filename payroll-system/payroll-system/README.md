# Employee Payroll Management System (Java + JDBC + MySQL)

A console-based Java application that manages employees, attendance, salaries, bonuses and payslips using JDBC against a MySQL database.

## Features (12 operations)

1. Add Employee
2. Update Employee Details
3. Delete Employee
4. View All Employees
5. Search Employee (by ID or Name)
6. Calculate Salary (with auto allowances, deductions, attendance penalty)
7. Generate Payslip (formatted text payslip)
8. Attendance Management (mark / view PRESENT, ABSENT, LEAVE)
9. Bonus Calculation (performance-based)
10. Department-wise Report
11. Sort Employees by Salary (asc / desc)
12. Monthly Salary Report
+ Admin Login (default `admin` / `admin123`)

## Project Layout

```
payroll-system/
├── README.md
├── database/
│   └── schema.sql                     # MySQL DDL + sample data
├── lib/                               # Drop mysql-connector-j-8.x.x.jar here
└── src/
    └── com/payroll/
        ├── Main.java                  # Console menu / entry point
        ├── auth/AdminAuth.java
        ├── db/DBConnection.java
        ├── model/   (Employee, Department, Salary, Attendance)
        ├── dao/     (EmployeeDAO, DepartmentDAO, SalaryDAO,
        │            AttendanceDAO, AdminDAO)
        ├── service/ (PayrollService, PayslipService, ReportService)
        └── util/InputUtil.java
```

## Database Setup

1. Install MySQL and start the server.
2. Run the schema:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
   This creates the `payroll_db` database with sample departments, employees and an admin login.
3. Edit `src/com/payroll/db/DBConnection.java` and update `URL`, `USER`, `PASSWORD` to match your MySQL credentials.

## Required JAR

Download the MySQL JDBC driver and place it in `lib/`:

- `mysql-connector-j-8.x.x.jar` — https://dev.mysql.com/downloads/connector/j/

## Compile & Run

### Linux / macOS
```bash
cd payroll-system
javac -cp "lib/*" -d out $(find src -name "*.java")
java  -cp "out:lib/*" com.payroll.Main
```

### Windows (cmd)
```bat
cd payroll-system
dir /s /b src\*.java > sources.txt
javac -cp "lib/*" -d out @sources.txt
java -cp "out;lib/*" com.payroll.Main
```

### IDE (Eclipse / IntelliJ / VS Code)
1. Import `payroll-system/` as a Java project (source folder: `src`).
2. Add `lib/mysql-connector-j-8.x.x.jar` to the build path / project dependencies.
3. Run `com.payroll.Main`.

## Default Login

```
Username: admin
Password: admin123
```

## Salary Formula

```
allowances = 20% HRA + 10% DA + 5% medical (of basic)
deductions = 12% PF + 5% tax (only if basic > 50000)
attendance penalty = (26 - presentDays) * (basic / 26)
net salary = basic + allowances + bonus - deductions - attendancePenalty
```

## Notes

- The schema uses foreign keys with `ON DELETE CASCADE` for salaries / attendance, and `ON DELETE SET NULL` for the employee's department.
- Attendance is unique per `(emp_id, att_date)`; re-marking the same date updates the status.
- All DAOs use `PreparedStatement` to prevent SQL injection.
