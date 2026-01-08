package com.mycompany.schoolmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class SchoolManagementSystem extends JFrame implements ActionListener {

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 18);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 20);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font TAB_FONT = new Font("Segoe UI", Font.BOLD, 18);

    private Connection conn;

    private JTextField stuIdField, stuNameField;
    private JButton addStuBtn, updateStuBtn, deleteStuBtn, searchStuBtn;

    private JTextField courseIdField, courseNameField;
    private JButton addCourseBtn, updateCourseBtn, deleteCourseBtn, searchCourseBtn;

    private JTextField gradeStuField, gradeCourseField, gradeScoreField, maxScoreField;
    private JButton addGradeBtn;

    private JTextField reportStuField, reportCourseField;
    private JButton markPresentBtn, markAbsentBtn, generateTranscriptBtn, generatePerformanceBtn;

    private final JButton logoutBtn;

    public SchoolManagementSystem() {
        setTitle("School Management System");
        setSize(950, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        connectDatabase();
        createTables();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(TAB_FONT);

        tabs.add("Students", studentPanel());
        tabs.add("Courses", coursePanel());
        tabs.add("Grades", gradePanel());
        tabs.add("Reports & Attendance", reportPanel());

        logoutBtn = new JButton("Logout");
        logoutBtn.setFont(BUTTON_FONT);
        logoutBtn.setPreferredSize(new Dimension(120, 40));
        logoutBtn.addActionListener((this));

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(logoutBtn);

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel studentPanel() {
        JPanel p = new JPanel(new GridLayout(5, 2, 15, 15));
        p.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        stuIdField = createField();
        stuNameField = createField();

        addStuBtn = createButton("Add Student");
        updateStuBtn = createButton("Update Student");
        deleteStuBtn = createButton("Delete Student");
        searchStuBtn = createButton("Search Student");

        p.add(createLabel("Student ID:")); p.add(stuIdField);
        p.add(createLabel("Student Name:")); p.add(stuNameField);
        p.add(addStuBtn); p.add(updateStuBtn);
        p.add(deleteStuBtn); p.add(searchStuBtn);

        return p;
    }

    private JPanel coursePanel() {
        JPanel p = new JPanel(new GridLayout(5, 2, 15, 15));
        p.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        courseIdField = createField();
        courseNameField = createField();

        addCourseBtn = createButton("Add Course");
        updateCourseBtn = createButton("Update Course");
        deleteCourseBtn = createButton("Delete Course");
        searchCourseBtn = createButton("Search Course");

        p.add(createLabel("Course ID:")); p.add(courseIdField);
        p.add(createLabel("Course Name:")); p.add(courseNameField);
        p.add(addCourseBtn); p.add(updateCourseBtn);
        p.add(deleteCourseBtn); p.add(searchCourseBtn);

        return p;
    }

    private JPanel gradePanel() {
        JPanel p = new JPanel(new GridLayout(5, 2, 15, 15));
        p.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        gradeStuField = createField();
        gradeCourseField = createField();
        gradeScoreField = createField();
        maxScoreField = createField();
        addGradeBtn = createButton("Add Grade");

        p.add(createLabel("Student ID:")); p.add(gradeStuField);
        p.add(createLabel("Course ID:")); p.add(gradeCourseField);
        p.add(createLabel("Score:")); p.add(gradeScoreField);
        p.add(createLabel("Over Score:")); p.add(maxScoreField);
        p.add(addGradeBtn); p.add(new JLabel());

        return p;
    }

    private JPanel reportPanel() {
        JPanel p = new JPanel(new GridLayout(5, 2, 15, 15));
        p.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        reportStuField = createField();
        reportCourseField = createField();

        markPresentBtn = createButton("Mark Present");
        markAbsentBtn = createButton("Mark Absent");
        generateTranscriptBtn = createButton("Generate Transcript");
        generatePerformanceBtn = createButton("Generate Performance");

        p.add(createLabel("Student ID:")); p.add(reportStuField);
        p.add(createLabel("Course ID:")); p.add(reportCourseField);
        p.add(markPresentBtn); p.add(markAbsentBtn);
        p.add(generateTranscriptBtn); p.add(generatePerformanceBtn);

        return p;
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setFont(FIELD_FONT);
        f.setHorizontalAlignment(JTextField.CENTER);
        f.setPreferredSize(new Dimension(250, 45));
        return f;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL_FONT);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private JButton createButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BUTTON_FONT);
        b.setPreferredSize(new Dimension(220, 50));
        b.addActionListener(this);
        return b;
    }

    private void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void info(String msg) { JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE); }

    private void connectDatabase() {
        try {
            String url = "jdbc:sqlite:school.db";
            conn = DriverManager.getConnection(url);
            System.out.println("Connected to SQLite.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Cannot connect to database!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void createTables() {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS students (id TEXT PRIMARY KEY, name TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS courses (id TEXT PRIMARY KEY, name TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS grades (studentId TEXT, courseId TEXT, score REAL, overScore REAL, PRIMARY KEY(studentId, courseId))");
            stmt.execute("CREATE TABLE IF NOT EXISTS attendance (studentId TEXT, courseId TEXT, presentDays INTEGER DEFAULT 0, absentDays INTEGER DEFAULT 0, PRIMARY KEY(studentId, courseId))");
        } catch (SQLException e) {
            error("Error creating tables: " + e.getMessage());
        }
    }

    private boolean studentExists(String id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM students WHERE id=?")) {
            ps.setString(1, id);
            return ps.executeQuery().next();
        } catch (SQLException e) {return false; }
    }

    private boolean courseExists(String id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM courses WHERE id=?")) {
            ps.setString(1, id);
            return ps.executeQuery().next();
        } catch (SQLException e) {return false; }
    }

    private boolean gradeExists(String studentId, String courseId) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM grades WHERE studentId=? AND courseId=?")) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            return ps.executeQuery().next();
        } catch (SQLException e) {return false; }
    }

    private boolean attendanceExists(String studentId, String courseId) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM attendance WHERE studentId=? AND courseId=?")) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            return ps.executeQuery().next();
        } catch (SQLException e) {return false; }
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        String stuId = stuIdField.getText().trim();
        String stuName = stuNameField.getText().trim();
        String courseId = courseIdField.getText().trim();
        String courseName = courseNameField.getText().trim();
        String gStuId = gradeStuField.getText().trim();
        String gCourseId = gradeCourseField.getText().trim();
        String gScoreStr = gradeScoreField.getText().trim();
        String gMaxStr = maxScoreField.getText().trim();
        String rStuId = reportStuField.getText().trim();
        String rCourseId = reportCourseField.getText().trim();

        try {
            if (e.getSource() == addStuBtn) {
                if (stuId.isEmpty() || stuName.isEmpty()) { error("Enter both ID and Name."); return; }
                if (studentExists(stuId)) { error("Student ID already exists."); return; }
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO students(id,name) VALUES(?,?)")) {
                    ps.setString(1, stuId); ps.setString(2, stuName); ps.executeUpdate();
                    info("Student added!");
                }
            }

            if (e.getSource() == updateStuBtn) {
                if (!studentExists(stuId)) { error("Student not found."); return; }
                if (stuName.isEmpty()) { error("Enter new name."); return; }
                try (PreparedStatement ps = conn.prepareStatement("UPDATE students SET name=? WHERE id=?")) {
                    ps.setString(1, stuName); ps.setString(2, stuId); ps.executeUpdate();
                    info("Student updated!");
                }
            }

            if (e.getSource() == deleteStuBtn) {
                if (!studentExists(stuId)) { error("Student not found."); return; }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM students WHERE id=?")) {
                    ps.setString(1, stuId); ps.executeUpdate();
                    info("Student deleted!");
                }
            }

            if (e.getSource() == searchStuBtn) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT name FROM students WHERE id=?")) {
                    ps.setString(1, stuId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) { stuNameField.setText(rs.getString("name")); info("Student found!"); }
                    else { error("Student not found."); }
                }
            }

            if (e.getSource() == addCourseBtn) {
                if (courseId.isEmpty() || courseName.isEmpty()) { error("Enter both ID and Name."); return; }
                if (courseExists(courseId)) { error("Course ID already exists."); return; }
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO courses(id,name) VALUES(?,?)")) {
                    ps.setString(1, courseId); ps.setString(2, courseName); ps.executeUpdate();
                    info("Course added!");
                }
            }
            if (e.getSource() == updateCourseBtn) {
                if (!courseExists(courseId)) { error("Course not found."); return; }
                if (courseName.isEmpty()) { error("Enter new Course Name."); return; }
                try (PreparedStatement ps = conn.prepareStatement("UPDATE courses SET name=? WHERE id=?")) {
                    ps.setString(1, courseName); ps.setString(2, courseId); ps.executeUpdate();
                    info("Course updated!");
                }
            }
            if (e.getSource() == deleteCourseBtn) {
                if (!courseExists(courseId)) { error("Course not found."); return; }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM courses WHERE id=?")) {
                    ps.setString(1, courseId); ps.executeUpdate();
                    info("Course deleted!");
                }
            }
            if (e.getSource() == searchCourseBtn) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT name FROM courses WHERE id=?")) {
                    ps.setString(1, courseId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) { courseNameField.setText(rs.getString("name")); info("Course found!"); }
                    else { error("Course not found."); }
                }
            }
            if (e.getSource() == addGradeBtn) {
                if (gStuId.isEmpty() || gCourseId.isEmpty() || gScoreStr.isEmpty() || gMaxStr.isEmpty()) { error("Enter all grade fields."); return; }
                if (!studentExists(gStuId)) { error("Student not found."); return; }
                if (!courseExists(gCourseId)) { error("Course not found."); return; }
                double score = Double.parseDouble(gScoreStr), overScore = Double.parseDouble(gMaxStr);
                if (score > overScore) { error("Score cannot exceed Over Score."); return; }
                if (gradeExists(gStuId, gCourseId)) {
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE grades SET score=?, overScore=? WHERE studentId=? AND courseId=?")) {
                        ps.setDouble(1, score); ps.setDouble(2, overScore); ps.setString(3, gStuId); ps.setString(4, gCourseId); ps.executeUpdate();
                        info("Grade updated!");
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement("INSERT INTO grades(studentId,courseId,score,overScore) VALUES(?,?,?,?)")) {
                        ps.setString(1, gStuId); ps.setString(2, gCourseId); ps.setDouble(3, score); ps.setDouble(4, overScore); ps.executeUpdate();
                        info("Grade added!");
                    }
                }
            }
            if (e.getSource() == markPresentBtn || e.getSource() == markAbsentBtn) {
                if (rStuId.isEmpty() || rCourseId.isEmpty()) { error("Enter Student ID and Course ID."); return; }
                if (!studentExists(rStuId)) { error("Student not found."); return; }
                if (!courseExists(rCourseId)) { error("Course not found."); return; }

                boolean present = (e.getSource() == markPresentBtn);

                if (attendanceExists(rStuId, rCourseId)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            present ?
                            "UPDATE attendance SET presentDays = presentDays + 1 WHERE studentId=? AND courseId=?" :
                            "UPDATE attendance SET absentDays = absentDays + 1 WHERE studentId=? AND courseId=?")) {
                        ps.setString(1, rStuId);
                        ps.setString(2, rCourseId);
                        ps.executeUpdate();
                        info("Attendance updated!");
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO attendance(studentId, courseId, presentDays, absentDays) VALUES(?,?,?,?)")) {
                        ps.setString(1, rStuId);
                        ps.setString(2, rCourseId);
                        ps.setInt(3, present ? 1 : 0);
                        ps.setInt(4, present ? 0 : 1);
                        ps.executeUpdate();
                        info("Attendance marked!");
                    }
                }
            }
if (e.getSource() == generateTranscriptBtn || e.getSource() == generatePerformanceBtn) {
    if (rStuId.isEmpty()) { error("Enter Student ID."); return; }
    if (!studentExists(rStuId)) { error("Student not found."); return; }

    StringBuilder report = new StringBuilder();
    String reportType = (e.getSource() == generateTranscriptBtn) ? "TRANSCRIPT" : "PERFORMANCE";
    report.append("================================").append(reportType).append("================================\n");
    report.append("Student ID: ").append(rStuId).append("\n\n");
    report.append(String.format(
    "%-10s %-30s %10s %10s %14s%n",
    "CourseID", "Course Name", "Score", "MaxScore", "Attendance%"
));
    report.append("------------------------------------------------------------------------------\n");

    try (PreparedStatement ps = conn.prepareStatement(
            "SELECT g.courseId, c.name AS courseName, g.score, g.overScore, " +
            "IFNULL(a.presentDays,0) AS presentDays, IFNULL(a.absentDays,0) AS absentDays " +
            "FROM grades g " +
            "JOIN courses c ON g.courseId = c.id " +
            "LEFT JOIN attendance a ON g.studentId=a.studentId AND g.courseId=a.courseId " +
            "WHERE g.studentId=?")) {

        ps.setString(1, rStuId);
        ResultSet rs = ps.executeQuery();

        double totalScore = 0, totalMax = 0;
        boolean hasGrades = false;

        while (rs.next()) {
            hasGrades = true;
            String courseIdDB = rs.getString("courseId");
            String courseNameDB = rs.getString("courseName");
            double score = rs.getDouble("score");
            double overScore = rs.getDouble("overScore");
            int presentDays = rs.getInt("presentDays");
            int absentDays = rs.getInt("absentDays");
            int totalDays = presentDays + absentDays;
            double attendancePercent = totalDays > 0 ? (presentDays * 100.0 / totalDays) : 0;

            report.append(String.format("%-10s %-30s %10.2f %10.2f %14.2f%n", courseIdDB, courseNameDB, score, overScore, attendancePercent
));
            totalScore += score;
            totalMax += overScore;
        }
        if (!hasGrades) {
            report.append("No grades recorded yet.\n");
        } else {
            double totalPercent = totalMax > 0 ? (totalScore / totalMax * 100) : 0;
            report.append("------------------------------------------------------------------------------\n");
            report.append(String.format("Total Score: %.2f / %.2f\n", totalScore, totalMax));
            report.append(String.format("Total Percentage: %.2f%%\n", totalPercent));
        }
JTextArea textArea = new JTextArea(report.toString());
textArea.setFont(new Font("Consolas", Font.PLAIN, 14));
textArea.setEditable(false);
textArea.setBackground(new Color(245, 245, 245));

JScrollPane scrollPane = new JScrollPane(textArea);
scrollPane.setPreferredSize(new Dimension(650, 350));

JOptionPane.showMessageDialog(
        this,
        scrollPane,
        reportType,
        JOptionPane.INFORMATION_MESSAGE
);

    } catch (SQLException ex) {
        error("Error generating report: " + ex.getMessage());
    }
}
            if (e.getSource() == logoutBtn) {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    LoginScreen login = new LoginScreen();
                    login.setVisible(true);
                });
            }

        } catch (NumberFormatException | SQLException ex) {
            error("Error: " + ex.getMessage());
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SchoolManagementSystem sms = new SchoolManagementSystem();
            sms.setVisible(true);
        });
    }
}
