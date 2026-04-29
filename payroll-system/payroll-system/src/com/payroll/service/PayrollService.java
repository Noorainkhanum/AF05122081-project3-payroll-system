package com.payroll.service;

import com.payroll.dao.AttendanceDAO;
import com.payroll.dao.EmployeeDAO;
import com.payroll.dao.SalaryDAO;
import com.payroll.model.Employee;
import com.payroll.model.Salary;

import java.sql.SQLException;

/**
 * Business logic for salary calculation and bonuses.
 *
 * Salary formula used:
 *   allowances = HRA (20% of basic) + DA (10% of basic) + medical (5% of basic)
 *   deductions = PF (12% of basic) + tax (5% of basic if basic > 50000, else 0)
 *   attendance penalty = (workingDays - presentDays) * (basic / workingDays)
 *   net = basic + allowances + bonus - deductions - attendancePenalty
 */
public class PayrollService {

    private static final int WORKING_DAYS = 26;

    private final EmployeeDAO   employeeDAO   = new EmployeeDAO();
    private final SalaryDAO     salaryDAO     = new SalaryDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    public Salary calculateSalary(int empId, String monthYear, double extraBonus) throws SQLException {
        Employee emp = employeeDAO.findById(empId);
        if (emp == null) throw new IllegalArgumentException("Employee not found: " + empId);

        double basic      = emp.getBasicSalary();
        double allowances = (basic * 0.20) + (basic * 0.10) + (basic * 0.05);
        double deductions = basic * 0.12 + (basic > 50000 ? basic * 0.05 : 0);

        int presentDays = attendanceDAO.countPresentDaysInMonth(empId, monthYear);
        double perDay   = basic / WORKING_DAYS;
        double penalty  = Math.max(0, (WORKING_DAYS - presentDays)) * perDay;
        deductions     += penalty;

        Salary s = new Salary(empId, monthYear, basic, allowances, deductions, extraBonus);
        int id = salaryDAO.saveSalary(s);
        s.setSalaryId(id);
        return s;
    }

    /** Performance bonus: 10% of basic if rating >= 4, 5% if >=3, else 0. */
    public double calculateBonus(double basic, int performanceRating) {
        if (performanceRating >= 4) return basic * 0.10;
        if (performanceRating >= 3) return basic * 0.05;
        return 0;
    }
}
