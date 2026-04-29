package com.payroll;

import com.payroll.auth.AdminAuth;
import com.payroll.dao.AttendanceDAO;
import com.payroll.dao.DepartmentDAO;
import com.payroll.dao.EmployeeDAO;
import com.payroll.model.Attendance;
import com.payroll.model.Department;
import com.payroll.model.Employee;
import com.payroll.model.Salary;
import com.payroll.service.PayrollService;
import com.payroll.service.PayslipService;
import com.payroll.service.ReportService;
import com.payroll.util.InputUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Console driver for the Employee Payroll Management System.
 *
 * Compile (from the payroll-system folder):
 *   javac -cp "lib/*" -d out $(find src -name "*.java")
 *
 * Run:
 *   java -cp "out:lib/*" com.payroll.Main      (Linux / macOS)
 *   java -cp "out;lib/*" com.payroll.Main      (Windows)
 */
public class Main {

    private static final EmployeeDAO    employeeDAO   = new EmployeeDAO();
    private static final DepartmentDAO  departmentDAO = new DepartmentDAO();
    private static final AttendanceDAO  attendanceDAO = new AttendanceDAO();
    private static final PayrollService payrollSrv    = new PayrollService();
    private static final PayslipService payslipSrv    = new PayslipService();
    private static final ReportService  reportSrv     = new ReportService();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // --- Optional admin login (Required: 'admin' / 'admin123' from schema)
        if (!new AdminAuth().login(sc)) return;

        boolean running = true;
        while (running) {
            printMenu();
            int choice = InputUtil.readInt(sc, "Choose an option: ");
            try {
                switch (choice) {
                    case 1  -> addEmployee(sc);
                    case 2  -> updateEmployee(sc);
                    case 3  -> deleteEmployee(sc);
                    case 4  -> viewAllEmployees();
                    case 5  -> searchEmployee(sc);
                    case 6  -> calculateSalary(sc);
                    case 7  -> generatePayslip(sc);
                    case 8  -> manageAttendance(sc);
                    case 9  -> bonusCalculation(sc);
                    case 10 -> System.out.println(reportSrv.departmentWiseReport());
                    case 11 -> sortEmployeesBySalary(sc);
                    case 12 -> monthlySalaryReport(sc);
                    case 0  -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        System.out.println("Goodbye!");
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n============================================");
        System.out.println("   EMPLOYEE PAYROLL MANAGEMENT SYSTEM");
        System.out.println("============================================");
        System.out.println(" 1.  Add Employee");
        System.out.println(" 2.  Update Employee");
        System.out.println(" 3.  Delete Employee");
        System.out.println(" 4.  View All Employees");
        System.out.println(" 5.  Search Employee (ID or Name)");
        System.out.println(" 6.  Calculate Salary");
        System.out.println(" 7.  Generate Payslip");
        System.out.println(" 8.  Mark / View Attendance");
        System.out.println(" 9.  Bonus Calculation");
        System.out.println(" 10. Department-wise Report");
        System.out.println(" 11. Sort Employees by Salary");
        System.out.println(" 12. Monthly Salary Report");
        System.out.println(" 0.  Exit");
        System.out.println("--------------------------------------------");
    }

    // -- Operation 1: Add ----------------------------------------------------
    private static void addEmployee(Scanner sc) throws SQLException {
        listDepartments();
        Employee e = new Employee();
        e.setName(InputUtil.readString(sc, "Name: "));
        e.setEmail(InputUtil.readString(sc, "Email: "));
        e.setPhone(InputUtil.readString(sc, "Phone: "));
        e.setDesignation(InputUtil.readString(sc, "Designation: "));
        e.setDeptId(InputUtil.readInt(sc, "Department ID: "));
        e.setBasicSalary(InputUtil.readDouble(sc, "Basic Salary: "));
        LocalDate jd = InputUtil.readDate(sc, "Join Date");
        e.setJoinDate(jd);
        int newId = employeeDAO.addEmployee(e);
        System.out.println("Employee added with ID: " + newId);
    }

    // -- Operation 2: Update -------------------------------------------------
    private static void updateEmployee(Scanner sc) throws SQLException {
        int id = InputUtil.readInt(sc, "Employee ID to update: ");
        Employee e = employeeDAO.findById(id);
        if (e == null) { System.out.println("Employee not found."); return; }
        System.out.println("Current details:\n" + e);
        System.out.println("Press Enter to keep existing value.");

        String name        = InputUtil.readString(sc, "Name [" + e.getName() + "]: ");
        String email       = InputUtil.readString(sc, "Email [" + e.getEmail() + "]: ");
        String phone       = InputUtil.readString(sc, "Phone [" + e.getPhone() + "]: ");
        String designation = InputUtil.readString(sc, "Designation [" + e.getDesignation() + "]: ");
        String deptStr     = InputUtil.readString(sc, "Department ID [" + e.getDeptId() + "]: ");
        String basicStr    = InputUtil.readString(sc, "Basic Salary [" + e.getBasicSalary() + "]: ");

        if (!name.isEmpty())        e.setName(name);
        if (!email.isEmpty())       e.setEmail(email);
        if (!phone.isEmpty())       e.setPhone(phone);
        if (!designation.isEmpty()) e.setDesignation(designation);
        if (!deptStr.isEmpty())     e.setDeptId(Integer.parseInt(deptStr));
        if (!basicStr.isEmpty())    e.setBasicSalary(Double.parseDouble(basicStr));

        System.out.println(employeeDAO.updateEmployee(e) ? "Updated." : "Update failed.");
    }

    // -- Operation 3: Delete -------------------------------------------------
    private static void deleteEmployee(Scanner sc) throws SQLException {
        int id = InputUtil.readInt(sc, "Employee ID to delete: ");
        System.out.println(employeeDAO.deleteEmployee(id) ? "Deleted." : "Employee not found.");
    }

    // -- Operation 4: View all ----------------------------------------------
    private static void viewAllEmployees() throws SQLException {
        List<Employee> all = employeeDAO.findAll();
        if (all.isEmpty()) { System.out.println("No employees found."); return; }
        all.forEach(System.out::println);
        System.out.println("Total: " + all.size());
    }

    // -- Operation 5: Search -------------------------------------------------
    private static void searchEmployee(Scanner sc) throws SQLException {
        System.out.println("1. By ID  2. By Name");
        int opt = InputUtil.readInt(sc, "Choose: ");
        if (opt == 1) {
            int id = InputUtil.readInt(sc, "Employee ID: ");
            Employee e = employeeDAO.findById(id);
            System.out.println(e == null ? "Not found." : e.toString());
        } else {
            String name = InputUtil.readString(sc, "Name (partial allowed): ");
            List<Employee> results = employeeDAO.findByName(name);
            if (results.isEmpty()) System.out.println("No matches.");
            else results.forEach(System.out::println);
        }
    }

    // -- Operation 6: Calculate Salary --------------------------------------
    private static void calculateSalary(Scanner sc) throws SQLException {
        int id        = InputUtil.readInt(sc, "Employee ID: ");
        String month  = InputUtil.readString(sc, "Month (yyyy-MM, e.g. 2026-04): ");
        double bonus  = InputUtil.readDouble(sc, "Extra bonus (0 if none): ");
        Salary s = payrollSrv.calculateSalary(id, month, bonus);
        System.out.println("Salary calculated and saved.");
        System.out.println(payslipSrv.generatePayslip(s));
    }

    // -- Operation 7: Generate Payslip --------------------------------------
    private static void generatePayslip(Scanner sc) throws SQLException {
        int id = InputUtil.readInt(sc, "Employee ID: ");
        Salary s = new com.payroll.dao.SalaryDAO().findLatestForEmployee(id);
        if (s == null) { System.out.println("No salary record. Run 'Calculate Salary' first."); return; }
        System.out.println(payslipSrv.generatePayslip(s));
    }

    // -- Operation 8: Attendance --------------------------------------------
    private static void manageAttendance(Scanner sc) throws SQLException {
        System.out.println("1. Mark attendance  2. View attendance for employee");
        int opt = InputUtil.readInt(sc, "Choose: ");
        if (opt == 1) {
            int id      = InputUtil.readInt(sc, "Employee ID: ");
            LocalDate d = InputUtil.readDate(sc, "Date");
            if (d == null) d = LocalDate.now();
            System.out.print("Status (PRESENT / ABSENT / LEAVE): ");
            String status = sc.nextLine().trim().toUpperCase();
            attendanceDAO.markAttendance(new Attendance(id, d, status));
            System.out.println("Attendance marked.");
        } else {
            int id = InputUtil.readInt(sc, "Employee ID: ");
            List<Attendance> list = attendanceDAO.findByEmployee(id);
            if (list.isEmpty()) System.out.println("No attendance records.");
            else list.forEach(a -> System.out.println(a.getAttDate() + " - " + a.getStatus()));
        }
    }

    // -- Operation 9: Bonus -------------------------------------------------
    private static void bonusCalculation(Scanner sc) throws SQLException {
        int id = InputUtil.readInt(sc, "Employee ID: ");
        Employee e = employeeDAO.findById(id);
        if (e == null) { System.out.println("Employee not found."); return; }
        int rating = InputUtil.readInt(sc, "Performance rating (1-5): ");
        double bonus = payrollSrv.calculateBonus(e.getBasicSalary(), rating);
        System.out.printf("Calculated bonus for %s: %.2f%n", e.getName(), bonus);
    }

    // -- Operation 11: Sort by Salary ---------------------------------------
    private static void sortEmployeesBySalary(Scanner sc) throws SQLException {
        System.out.println("1. Ascending  2. Descending");
        int opt = InputUtil.readInt(sc, "Choose: ");
        List<Employee> list = employeeDAO.findAllSortedBySalary(opt == 1);
        list.forEach(System.out::println);
    }

    // -- Operation 12: Monthly Report ---------------------------------------
    private static void monthlySalaryReport(Scanner sc) throws SQLException {
        String month = InputUtil.readString(sc, "Month (yyyy-MM): ");
        System.out.println(reportSrv.monthlySalaryReport(month));
    }

    // -- Helpers -------------------------------------------------------------
    private static void listDepartments() throws SQLException {
        System.out.println("Available departments:");
        for (Department d : departmentDAO.findAll()) System.out.println("  " + d);
    }
}
