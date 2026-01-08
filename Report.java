package com.mycompany.schoolmanagementsystem;

import java.util.List;

public class Report {

    public static String generateTranscript(String studentId, List<Grade> grades, List<Course> courses) {
        StringBuilder sb = new StringBuilder();
        sb.append("Transcript for Student ID: ").append(studentId).append("\n\n");

        double totalScore = 0;
        double totalOver = 0;

        for (Grade g : grades) {
            if (g.getStudentId().equals(studentId)) {
                String courseName = courses.stream()
                        .filter(c -> c.getId().equals(g.getCourseId()))
                        .map(Course::getName)
                        .findFirst()
                        .orElse("Unknown Course");

                sb.append(courseName)
                  .append(" | Score: ").append(g.getFormattedScore())
                  .append(" / ").append(g.getFormattedOverScore())
                  .append("\n");

                totalScore += g.getScore();
                totalOver += g.getOverScore();
            }
        }

        sb.append("\nTotal Score: ").append(String.format("%.2f", totalScore))
          .append(" / ").append(String.format("%.2f", totalOver));

        return sb.toString();
    }

    public static String generatePerformance(String studentId, List<Grade> grades) {
        StringBuilder sb = new StringBuilder();
        sb.append("Performance for Student ID: ").append(studentId).append("\n\n");

        double totalScore = 0;
        double totalOver = 0;
        int count = 0;

        for (Grade g : grades) {
            if (g.getStudentId().equals(studentId)) {
                totalScore += g.getScore();
                totalOver += g.getOverScore();
                count++;
            }
        }

        if (count == 0) return "No grades available for this student.";

        double percentage = (totalScore / totalOver) * 100;
        sb.append("Overall Percentage: ").append(String.format("%.2f", percentage)).append("%\n");

        if (percentage >= 90) sb.append("Performance: Excellent");
        else if (percentage >= 75) sb.append("Performance: Good");
        else if (percentage >= 50) sb.append("Performance: Average");
        else sb.append("Performance: Needs Improvement");

        return sb.toString();
    }
}
