package com.payroll.service;

import com.payroll.dao.DepartmentDAO;
import com.payroll.dao.EmployeeDAO;
import com.payroll.dao.SalaryDAO;
import com.payroll.model.Department;
import com.payroll.model.Employee;
import com.payroll.model.Salary;

import java.sql.SQLException;
import java.util.List;

public class ReportService {

    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final EmployeeDAO   employeeDAO   = new EmployeeDAO();
    private final SalaryDAO     salaryDAO     = new SalaryDAO();

    public String departmentWiseReport() throws SQLException {
        StringBuilder sb = new StringBuilder();
        List<Department> departments = departmentDAO.findAll();
        for (Department d : departments) {
            sb.append("\n=== ").append(d.getDeptName())
              .append(" (ID ").append(d.getDeptId()).append(") ===\n");
            List<Employee> emps = employeeDAO.findByDepartment(d.getDeptId());
            if (emps.isEmpty()) {
                sb.append("  (no employees)\n");
                continue;
            }
            double total = 0;
            for (Employee e : emps) {
                sb.append("  ").append(e).append("\n");
                total += e.getBasicSalary();
            }
            sb.append(String.format("  -> %d employee(s) | Total Basic: %.2f%n",
                                    emps.size(), total));
        }
        return sb.toString();
    }

    public String monthlySalaryReport(String monthYear) throws SQLException {
        StringBuilder sb = new StringBuilder();
        List<Salary> records = salaryDAO.findByMonth(monthYear);
        sb.append("\n=== Salary Report for ").append(monthYear).append(" ===\n");
        if (records.isEmpty()) {
            sb.append("No salary records generated for this month.\n");
            return sb.toString();
        }
        double total = 0;
        for (Salary s : records) {
            Employee e = employeeDAO.findById(s.getEmpId());
            String name = e == null ? "-" : e.getName();
            sb.append(String.format("  EmpID:%-4d %-22s | Net: %.2f%n",
                                    s.getEmpId(), name, s.getNetSalary()));
            total += s.getNetSalary();
        }
        sb.append(String.format("  ---------------------------------------%n"));
        sb.append(String.format("  TOTAL PAYOUT: %.2f%n", total));
        return sb.toString();
    }
}
