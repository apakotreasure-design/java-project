import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentDashboard extends JFrame {
    private final String studentName;
    private final String regNo;
    private final String paycode;
    private final DatabaseOperations db; // Injected database object

    public StudentDashboard(String name, String regNo, String paycode, DatabaseOperations db) {
        this.studentName = name;
        this.regNo = regNo;
        this.paycode = paycode;
        this.db = db;

        setTitle("Student Dashboard - " + name);
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        FrameUtil.setFrameIcon(this);

        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 118, 210));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        add(Header.createHeader(), BorderLayout.NORTH);

        JLabel titleLabel = new JLabel("Student Dashboard", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // ===== MAIN BUTTON AREA =====
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JPanel mainPanel = new JPanel(new GridLayout(8, 1, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));
        mainPanel.setBackground(Color.WHITE);

        JButton viewGradesBtn = new JButton("View Grades");
        JButton payTuitionBtn = new JButton("Make Tuition Payment");
        JButton updateProfileBtn = new JButton("Update Profile");
        JButton dropCourseBtn = new JButton("Drop Course");
        JLabel viewHistoryLabel = new JLabel("View Payment History", SwingConstants.CENTER);
        JLabel downloadReportLabel = new JLabel("Download Payment Report", SwingConstants.CENTER);
        JLabel attendanceLabel = new JLabel("Register Attendance", SwingConstants.CENTER);
        JLabel viewAnnouncementLabel = new JLabel("View Announcements", SwingConstants.CENTER);
        JButton logoutBtn = new JButton("Logout");
        bottomPanel.add(logoutBtn);

        Font btnFont = new Font("Segoe UI", Font.BOLD, 15);
        for (JButton b : new JButton[]{viewGradesBtn, payTuitionBtn, updateProfileBtn, dropCourseBtn}) {
            b.setFont(btnFont);
            b.setFocusPainted(false);
            b.setBackground(new Color(66, 133, 244));
            b.setForeground(Color.WHITE);
            mainPanel.add(b);
        }

        for (JLabel label : new JLabel[]{viewHistoryLabel, downloadReportLabel, attendanceLabel, viewAnnouncementLabel}) {
            label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            label.setForeground(new Color(0, 51, 102));
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            mainPanel.add(label);
        }

        add(mainPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // ===== BUTTON ACTIONS =====
        updateProfileBtn.addActionListener(e -> {
            new UpdateProfileForm(studentName, regNo, paycode, db); // pass db
            dispose();
        });

        attendanceLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new StudentAttendanceForm(); 
            }
        });

        viewAnnouncementLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new ViewAnnouncementsWindow(regNo, db);
            }
        });

        payTuitionBtn.addActionListener(e -> new PaymentForm(studentName, regNo, paycode, db)); // pass db

        viewGradesBtn.addActionListener(e -> {
            new ViewMarksWindow(regNo, db); 
            dispose();
        });

        viewHistoryLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new PaymentHistoryDialog(StudentDashboard.this, regNo, paycode, db); // pass db
            }
        });

        dropCourseBtn.addActionListener(e -> dropCourse());
        downloadReportLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                PaymentReport.exportPaymentReport(studentName, regNo, paycode, db);
            }
        });

        logoutBtn.addActionListener(e -> {
            new LoginForm().setVisible(true); 
            dispose();
        });

        setVisible(true);
        showLatestAnnouncements(regNo);
    }

    // ===== DROP COURSE =====
    private void dropCourse() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to drop your course?\nThis will permanently delete all your records.",
                "Confirm Drop Course",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = db.connect()) {

                String delPayments = "DELETE FROM student_payments WHERE regNo = ?";
                try (PreparedStatement ps1 = conn.prepareStatement(delPayments)) {
                    ps1.setString(1, regNo);
                    ps1.executeUpdate();
                }

                String delLogin = "DELETE FROM student_login WHERE paycode = ?";
                try (PreparedStatement ps2 = conn.prepareStatement(delLogin)) {
                    ps2.setString(1, paycode);
                    ps2.executeUpdate();
                }

                String delStudent = "DELETE FROM registered_students WHERE regNo = ?";
                try (PreparedStatement ps3 = conn.prepareStatement(delStudent)) {
                    ps3.setString(1, regNo);
                    ps3.executeUpdate();
                }

                JOptionPane.showMessageDialog(
                        this,
                        "You have successfully dropped your course.\nAll records have been deleted.",
                        "Course Dropped",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();
                new RegistrationForm(db).setVisible(true); 

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error dropping course: " + ex.getMessage());
            } finally {
                db.closeConnection();
            }
        }
    }

    // ===== SHOW ANNOUNCEMENTS =====
    private void showLatestAnnouncements(String studentRegNo) {
        try (Connection conn = db.connect()) {

            String courseQuery = "SELECT course FROM registered_students WHERE regNo = ?";
            try (PreparedStatement psCourse = conn.prepareStatement(courseQuery)) {
                psCourse.setString(1, studentRegNo);
                try (ResultSet rsCourse = psCourse.executeQuery()) {
                    if (!rsCourse.next()) {
                        JOptionPane.showMessageDialog(this, "No course found for student " + studentRegNo);
                        return;
                    }
                    String studentCourse = rsCourse.getString("course");

                    String query = """
                            SELECT a.title, a.content, DATE(a.date_created) AS date_created,
                                   l.name AS lecturer_name, l.email AS lecturer_email, a.course_unit
                            FROM announcements a
                            JOIN lecturers l ON a.lecturer_id = l.lecturer_id
                            WHERE a.course = ?
                            ORDER BY a.date_created DESC
                            LIMIT 3
                        """;

                    try (PreparedStatement ps = conn.prepareStatement(query)) {
                        ps.setString(1, studentCourse);
                        try (ResultSet rs = ps.executeQuery()) {
                            StringBuilder sb = new StringBuilder();
                            while (rs.next()) {
                                sb.append(rs.getDate("date_created")).append(" - ")
                                        .append(rs.getString("title")).append("\n")
                                        .append("[").append(rs.getString("course_unit")).append("]\n")
                                        .append(rs.getString("content")).append("\n")
                                        .append("Posted by: ").append(rs.getString("lecturer_name"))
                                        .append(" (").append(rs.getString("lecturer_email")).append(")\n\n");
                            }

                            if (sb.length() > 0) {
                                JOptionPane.showMessageDialog(this, sb.toString(), "Latest Announcements", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(this, "No recent announcements for your course.");
                            }
                        }
                    }
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading announcements: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }
}
