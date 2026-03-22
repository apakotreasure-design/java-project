import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewAnnouncementsWindow extends JFrame {
    private final String studentRegNo;
    private final DatabaseOperations db;

    public ViewAnnouncementsWindow(String studentRegNo, DatabaseOperations db) {
        this.studentRegNo = studentRegNo;
        this.db = db;

        setTitle("View Announcements");
        setSize(700, 500);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        FrameUtil.setFrameIcon(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Title", "Content", "Course Unit", "Lecturer", "Date"}, 0
        );
        JTable table = new JTable(model);
        table.setEnabled(false);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadAnnouncements(model);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> {
            new StudentDashboard("Student", studentRegNo, "", db).setVisible(true);
            dispose();
        });
        add(backBtn, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadAnnouncements(DefaultTableModel model) {
        Connection conn = db.connect();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Cannot connect to database.");
            return;
        }

        ResultSet rsCourse = null;
        ResultSet rsAnn = null;
        try {
            // 1️⃣ Get the student's course
            rsCourse = db.fetchData("SELECT course FROM registered_students WHERE regNo = ?", studentRegNo);
            if (!rsCourse.next()) {
                JOptionPane.showMessageDialog(this, "No course found for student " + studentRegNo);
                return;
            }
            String studentCourse = rsCourse.getString("course");

            // 2️⃣ Fetch announcements
            rsAnn = db.fetchData("""
                    SELECT a.title, a.content, a.course_unit, l.name AS lecturer_name, a.date_created
                    FROM announcements a
                    JOIN lecturers l ON a.lecturer_id = l.lecturer_id
                    WHERE a.course = ?
                    ORDER BY a.date_created DESC
                    """, studentCourse);

            boolean found = false;
            while (rsAnn.next()) {
                found = true;
                model.addRow(new Object[]{
                        rsAnn.getString("title"),
                        rsAnn.getString("content"),
                        rsAnn.getString("course_unit"),
                        rsAnn.getString("lecturer_name"),
                        rsAnn.getTimestamp("date_created")
                });
            }

            if (!found) {
                JOptionPane.showMessageDialog(this, "No announcements for your course yet.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading announcements: " + e.getMessage());
        } finally {
            try {
                if (rsCourse != null) rsCourse.close();
                if (rsAnn != null) rsAnn.close();
                db.closeConnection();
            } catch (SQLException ignored) {}
        }
    }
}
