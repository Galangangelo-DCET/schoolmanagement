package com.mycompany.schoolmanagementsystem;

import java.text.DecimalFormat;

public class Grade {
    private final String studentId;
    private final String courseId;
    private double score;
    private double overScore;

    private static final DecimalFormat df = new DecimalFormat("0.00");

    public Grade(String studentId, String courseId, double score, double overScore) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.score = score;
        this.overScore = overScore;
    }

    public String getStudentId() { return studentId; }
    public String getCourseId() { return courseId; }
    public double getScore() { return score; }
    public double getOverScore() { return overScore; }

    public void setScore(double score) { this.score = score; }
    public void setOverScore(double overScore) { this.overScore = overScore; }

    public String getFormattedScore() { return df.format(score); }
    public String getFormattedOverScore() { return df.format(overScore); }
}
