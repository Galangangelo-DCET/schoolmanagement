package com.mycompany.schoolmanagementsystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Attendance {
    private final String studentId;
    private final String courseId;
    private final int presentDays;
    private final int absentDays;

    public Attendance(String studentId, String courseId, int presentDays, int absentDays) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.presentDays = presentDays;
        this.absentDays = absentDays;
    }
    public String getStudentId() { return studentId; }
    
    public String getCourseId() { return courseId; }
    public int getPresentDays() { return presentDays; }
    public int getAbsentDays() { return absentDays; }

    public double getAttendancePercentage() {
        int total = presentDays + absentDays;
        return total == 0 ? 0 : (presentDays * 100.0 / total);
    }
    public static Attendance loadFromDatabase(Connection conn, String studentId, String courseId) throws SQLException {
        
        String sql = "SELECT presentDays, absentDays FROM attendance WHERE studentId=? AND courseId=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Attendance(studentId, courseId, rs.getInt("presentDays"), rs.getInt("absentDays"));
            } else {
                return new Attendance(studentId, courseId, 0, 0); 
            }
        }
    }

    public static void markPresent(Connection conn, String studentId, String courseId) throws SQLException {
        if (exists(conn, studentId, courseId)) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE attendance SET presentDays = presentDays + 1 WHERE studentId=? AND courseId=?")) {
                ps.setString(1, studentId);
                ps.setString(2, courseId);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO attendance(studentId, courseId, presentDays, absentDays) VALUES(?,?,?,?)")) {
                ps.setString(1, studentId);
                ps.setString(2, courseId);
                ps.setInt(3, 1);
                ps.setInt(4, 0);
                ps.executeUpdate();
            }
        }
    }

    public static void markAbsent(Connection conn, String studentId, String courseId) throws SQLException {
        if (exists(conn, studentId, courseId)) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE attendance SET absentDays = absentDays + 1 WHERE studentId=? AND courseId=?")) {
                ps.setString(1, studentId);
                ps.setString(2, courseId);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO attendance(studentId, courseId, presentDays, absentDays) VALUES(?,?,?,?)")) {
                ps.setString(1, studentId);
                ps.setString(2, courseId);
                ps.setInt(3, 0);
                ps.setInt(4, 1);
                ps.executeUpdate();
            }
        }
    }

    private static boolean exists(Connection conn, String studentId, String courseId) throws SQLException {
        String sql = "SELECT 1 FROM attendance WHERE studentId=? AND courseId=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            return ps.executeQuery().next();
        }
    }
}