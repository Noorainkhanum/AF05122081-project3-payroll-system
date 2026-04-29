package com.payroll.dao;

import com.payroll.db.DBConnection;
import com.payroll.model.Department;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {

    public List<Department> findAll() throws SQLException {
        List<Department> list = new ArrayList<>();
        String sql = "SELECT dept_id, dept_name FROM department ORDER BY dept_name";
        try (Connection con = DBConnection.getConnection();
             Statement st   = con.createStatement();
             ResultSet rs   = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Department(rs.getInt("dept_id"), rs.getString("dept_name")));
            }
        }
        return list;
    }

    public Department findById(int deptId) throws SQLException {
        String sql = "SELECT dept_id, dept_name FROM department WHERE dept_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Department(rs.getInt("dept_id"), rs.getString("dept_name"));
                }
            }
        }
        return null;
    }
}
