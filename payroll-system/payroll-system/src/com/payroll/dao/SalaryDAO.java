package com.payroll.dao;

import com.payroll.db.DBConnection;
import com.payroll.model.Salary;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalaryDAO {

    public int saveSalary(Salary s) throws SQLException {
        String sql = "INSERT INTO salary (emp_id, month_year, basic, allowances, deductions, bonus, net_salary) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getEmpId());
            ps.setString(2, s.getMonthYear());
            ps.setDouble(3, s.getBasic());
            ps.setDouble(4, s.getAllowances());
            ps.setDouble(5, s.getDeductions());
            ps.setDouble(6, s.getBonus());
            ps.setDouble(7, s.getNetSalary());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public Salary findLatestForEmployee(int empId) throws SQLException {
        String sql = "SELECT * FROM salary WHERE emp_id = ? ORDER BY generated_on DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Salary> findByMonth(String monthYear) throws SQLException {
        List<Salary> list = new ArrayList<>();
        String sql = "SELECT * FROM salary WHERE month_year = ? ORDER BY emp_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, monthYear);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Salary mapRow(ResultSet rs) throws SQLException {
        Salary s = new Salary();
        s.setSalaryId(rs.getInt("salary_id"));
        s.setEmpId(rs.getInt("emp_id"));
        s.setMonthYear(rs.getString("month_year"));
        s.setBasic(rs.getDouble("basic"));
        s.setAllowances(rs.getDouble("allowances"));
        s.setDeductions(rs.getDouble("deductions"));
        s.setBonus(rs.getDouble("bonus"));
        s.setNetSalary(rs.getDouble("net_salary"));
        return s;
    }
}
