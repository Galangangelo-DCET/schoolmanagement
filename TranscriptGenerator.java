package com.mycompany.schoolmanagementsystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TranscriptGenerator {

    public static String generateTranscript(Connection conn, String studentId) throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("===== TRANSCRIPT =====\n");
        sb.append("Student ID: ").append(studentId).append("\n\n");
        sb.append(String.format("%-25s %-10s %-10s %-10s %-10s %-15s\n",
                "Course", "Score", "Over", "Percent", "Grade", "Attendance%"));
        sb.append("------------------------------------------------------------------\n");

        String sql = "SELECT g.courseId, c.name, g.score, g.overScore, " +
                     "IFNULL(a.presentDays,0) AS presentDays, IFNULL(a.absentDays,0) AS absentDays " +
                     "FROM grades g " +
                     "JOIN courses c ON g.courseId=c.id " +
                     "LEFT JOIN attendance a ON g.studentId=a.studentId AND g.courseId=a.courseId " +
                     "WHERE g.studentId=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();

            double totalScore = 0, totalMax = 0;
            boolean hasGrades = false;

            while (rs.next()) {
                hasGrades = true;
                var courseName = rs.getString("name");
                double score = rs.getDouble("score");
                double overScore = rs.getDouble("overScore");
                int present = rs.getInt("presentDays");
                int absent = rs.getInt("absentDays");
                int totalDays = present + absent;
                double percent = (score / overScore) * 100;
                String grade = letterGrade(percent);
                double attPercent = totalDays > 0 ? (present * 100.0 / totalDays) : 0;

                sb.append(String.format("%-25s %-10.2f %-10.2f %-10.2f %-10s %-15.2f\n",
                        courseName, score, overScore, percent, grade, attPercent));

                totalScore += score;
                totalMax += overScore;
            }

            if (!hasGrades) {
                sb.append("No grades recorded yet.\n");
            } else {
                double totalPercent = (totalScore / totalMax) * 100;
                sb.append("------------------------------------------------------------------\n");
                sb.append(String.format("%-25s %-10.2f %-10.2f %-10.2f %-10s %-15s\n",
                        "TOTAL", totalScore, totalMax, totalPercent, letterGrade(totalPercent), ""));
            }
        }

        return sb.toString();
    }

    private static String letterGrade(double percent) {
        if (percent >= 90) return "A";
        if (percent >= 80) return "B";
        if (percent >= 70) return "C";
        if (percent >= 60) return "D";
        return "F";
    }
}
