package com.payroll.dao;

import com.payroll.db.DBConnection;
import com.payroll.model.Attendance;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    /** Insert or update today's attendance record for an employee. */
    public void markAttendance(Attendance a) throws SQLException {
        String sql = "INSERT INTO attendance (emp_id, att_date, status) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status = VALUES(status)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getEmpId());
            ps.setDate(2, Date.valueOf(a.getAttDate()));
            ps.setString(3, a.getStatus());
            ps.executeUpdate();
        }
    }

    public List<Attendance> findByEmployee(int empId) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE emp_id = ? ORDER BY att_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Count of PRESENT days for an employee in a given month (yyyy-MM). */
    public int countPresentDaysInMonth(int empId, String monthYear) throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance " +
                     "WHERE emp_id = ? AND status = 'PRESENT' AND DATE_FORMAT(att_date, '%Y-%m') = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setString(2, monthYear);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setAttId(rs.getInt("att_id"));
        a.setEmpId(rs.getInt("emp_id"));
        Date d = rs.getDate("att_date");
        if (d != null) a.setAttDate(d.toLocalDate());
        a.setStatus(rs.getString("status"));
        return a;
    }
}
