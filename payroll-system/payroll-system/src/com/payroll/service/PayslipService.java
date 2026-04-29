package com.payroll.service;

import com.payroll.dao.EmployeeDAO;
import com.payroll.model.Employee;
import com.payroll.model.Salary;

import java.sql.SQLException;

public class PayslipService {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public String generatePayslip(Salary s) throws SQLException {
        Employee emp = employeeDAO.findById(s.getEmpId());
        if (emp == null) return "Employee not found.";

        StringBuilder sb = new StringBuilder();
        String line = "+--------------------------------------------------+\n";
        sb.append(line);
        sb.append("|              PAYSLIP - ").append(s.getMonthYear())
          .append("                   |\n");
        sb.append(line);
        sb.append(String.format("| Employee ID  : %-33d |%n", emp.getEmpId()));
        sb.append(String.format("| Name         : %-33s |%n", emp.getName()));
        sb.append(String.format("| Department   : %-33s |%n",
                                emp.getDeptName() == null ? "-" : emp.getDeptName()));
        sb.append(String.format("| Designation  : %-33s |%n",
                                emp.getDesignation() == null ? "-" : emp.getDesignation()));
        sb.append(line);
        sb.append(String.format("| Basic Salary : %-33.2f |%n", s.getBasic()));
        sb.append(String.format("| Allowances   : %-33.2f |%n", s.getAllowances()));
        sb.append(String.format("| Bonus        : %-33.2f |%n", s.getBonus()));
        sb.append(String.format("| Deductions   : %-33.2f |%n", s.getDeductions()));
        sb.append(line);
        sb.append(String.format("| NET SALARY   : %-33.2f |%n", s.getNetSalary()));
        sb.append(line);
        return sb.toString();
    }
}
