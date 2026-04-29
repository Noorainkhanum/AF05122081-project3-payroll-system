package com.payroll.dao;

import com.payroll.db.DBConnection;
import com.payroll.model.Employee;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    /** Insert a new employee. Returns the generated employee id. */
    public int addEmployee(Employee e) throws SQLException {
        String sql = "INSERT INTO employee (name, email, phone, designation, dept_id, basic_salary, join_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getEmail());
            ps.setString(3, e.getPhone());
            ps.setString(4, e.getDesignation());
            if (e.getDeptId() > 0) ps.setInt(5, e.getDeptId());
            else ps.setNull(5, Types.INTEGER);
            ps.setDouble(6, e.getBasicSalary());
            if (e.getJoinDate() != null) ps.setDate(7, Date.valueOf(e.getJoinDate()));
            else ps.setNull(7, Types.DATE);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    /** Update employee details. Returns true if a row was changed. */
    public boolean updateEmployee(Employee e) throws SQLException {
        String sql = "UPDATE employee SET name=?, email=?, phone=?, designation=?, dept_id=?, " +
                     "basic_salary=?, join_date=? WHERE emp_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getEmail());
            ps.setString(3, e.getPhone());
            ps.setString(4, e.getDesignation());
            if (e.getDeptId() > 0) ps.setInt(5, e.getDeptId());
            else ps.setNull(5, Types.INTEGER);
            ps.setDouble(6, e.getBasicSalary());
            if (e.getJoinDate() != null) ps.setDate(7, Date.valueOf(e.getJoinDate()));
            else ps.setNull(7, Types.DATE);
            ps.setInt(8, e.getEmpId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteEmployee(int empId) throws SQLException {
        String sql = "DELETE FROM employee WHERE emp_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            return ps.executeUpdate() > 0;
        }
    }

    public Employee findById(int empId) throws SQLException {
        String sql = baseSelect() + " WHERE e.emp_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Employee> findByName(String namePart) throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = baseSelect() + " WHERE e.name LIKE ? ORDER BY e.name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + namePart + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Employee> findAll() throws SQLException {
        return query(baseSelect() + " ORDER BY e.emp_id");
    }

    public List<Employee> findAllSortedBySalary(boolean ascending) throws SQLException {
        return query(baseSelect() + " ORDER BY e.basic_salary " + (ascending ? "ASC" : "DESC"));
    }

    public List<Employee> findByDepartment(int deptId) throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = baseSelect() + " WHERE e.dept_id = ? ORDER BY e.name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // --- Helpers --------------------------------------------------------

    private String baseSelect() {
        return "SELECT e.emp_id, e.name, e.email, e.phone, e.designation, " +
               "       e.dept_id, d.dept_name, e.basic_salary, e.join_date " +
               "FROM employee e LEFT JOIN department d ON e.dept_id = d.dept_id";
    }

    private List<Employee> query(String sql) throws SQLException {
        List<Employee> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st   = con.createStatement();
             ResultSet rs   = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setEmpId(rs.getInt("emp_id"));
        e.setName(rs.getString("name"));
        e.setEmail(rs.getString("email"));
        e.setPhone(rs.getString("phone"));
        e.setDesignation(rs.getString("designation"));
        e.setDeptId(rs.getInt("dept_id"));
        e.setDeptName(rs.getString("dept_name"));
        e.setBasicSalary(rs.getDouble("basic_salary"));
        Date jd = rs.getDate("join_date");
        if (jd != null) e.setJoinDate(jd.toLocalDate());
        return e;
    }
}
