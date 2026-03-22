import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminReportsWindow extends JFrame {

    private DefaultTableModel courseModel;

    public AdminReportsWindow() {
        setTitle("Admin Summary Reports");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        FrameUtil.setFrameIcon(this);

        // --- Top Panel: Overall Summary ---
        JPanel summaryPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Overall Summary"));

        JLabel totalStudentsLabel = new JLabel();
        JLabel totalCoursesLabel = new JLabel();
        JLabel fullPaidLabel = new JLabel();

        JButton backButton = new JButton("← Back to Dashboard");
        backButton.setBackground(new Color(220, 53, 69));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            dispose();
            new AdminDashboard().setVisible(true);
        });

        summaryPanel.add(totalStudentsLabel);
        summaryPanel.add(totalCoursesLabel);
        summaryPanel.add(fullPaidLabel);

        add(summaryPanel, BorderLayout.NORTH);
        add(backButton, BorderLayout.SOUTH);

        // --- Center Panel: Performance Table ---
        courseModel = new DefaultTableModel(
                new Object[]{"Course Name", "Enrolled Students", "A / A++", "F Grades"}, 0
        );
        JTable courseTable = new JTable(courseModel);
        JScrollPane tableScroll = new JScrollPane(courseTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Performance by Course"));

        add(tableScroll, BorderLayout.CENTER);

        // Load summary and course data
        loadOverallSummary(totalStudentsLabel, totalCoursesLabel, fullPaidLabel);
        loadCoursePerformance();

        setVisible(true);
    }

    
    // Load Overall Summary using DatabaseOperations
    // ----------------------------------------------------------
    private void loadOverallSummary(JLabel totalStudentsLabel, JLabel totalCoursesLabel, JLabel fullPaidLabel) {
        DatabaseOperations db = new MySQLDatabase();
        Connection conn = db.connect();

        try {
            // Query total students
            ResultSet rs = db.fetchData("SELECT COUNT(*) AS cnt FROM registered_students");
            if (rs.next()) totalStudentsLabel.setText("Total Students: " + rs.getInt("cnt"));
            rs.close();

            // Query total courses
            rs = db.fetchData("SELECT COUNT(*) AS cnt FROM courses");
            if (rs.next()) totalCoursesLabel.setText("Total Courses: " + rs.getInt("cnt"));
            rs.close();

            // Query students who are fully paid
            rs = db.fetchData("SELECT COUNT(*) AS cnt FROM student_payments WHERE total_paid >= 4400000");
            if (rs.next()) fullPaidLabel.setText("Students Fully Paid: " + rs.getInt("cnt"));
            rs.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading overall summary: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    // ----------------------------------------------------------
    // Load Course Performance using DatabaseOperations
    // ----------------------------------------------------------
    private void loadCoursePerformance() {
        courseModel.setRowCount(0);
        DatabaseOperations db = new MySQLDatabase();
        Connection conn = db.connect();

        try {
            ResultSet courses = db.fetchData("SELECT course_name FROM courses ORDER BY course_name");

            while (courses.next()) {
                String course = courses.getString("course_name");

                // Enrolled students count
                PreparedStatement psEnrolled = conn.prepareStatement(
                        "SELECT COUNT(*) AS cnt FROM registered_students WHERE course = ?"
                );
                psEnrolled.setString(1, course);
                ResultSet rsEnrolled = psEnrolled.executeQuery();
                int enrolled = rsEnrolled.next() ? rsEnrolled.getInt("cnt") : 0;
                rsEnrolled.close();
                psEnrolled.close();

                // Count A/A++
                PreparedStatement psA = conn.prepareStatement(
                        "SELECT COUNT(*) AS cnt FROM student_marks sm " +
                                "JOIN registered_students s ON sm.regNo = s.regNo " +
                                "WHERE sm.grade IN ('A','A++') AND s.course = ?"
                );
                psA.setString(1, course);
                ResultSet rsA = psA.executeQuery();
                int aCount = rsA.next() ? rsA.getInt("cnt") : 0;
                rsA.close();
                psA.close();

                // Count F grades
                PreparedStatement psF = conn.prepareStatement(
                        "SELECT COUNT(*) AS cnt FROM student_marks sm " +
                                "JOIN registered_students s ON sm.regNo = s.regNo " +
                                "WHERE sm.grade = 'F' AND s.course = ?"
                );
                psF.setString(1, course);
                ResultSet rsF = psF.executeQuery();
                int fCount = rsF.next() ? rsF.getInt("cnt") : 0;
                rsF.close();
                psF.close();

                // Add results to table
                courseModel.addRow(new Object[]{course, enrolled, aCount, fCount});
            }

            courses.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading course performance: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }
}
