import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PostAnnouncementsWindow extends JFrame {
    private final DatabaseOperations db;
    private final String lecturerId;
    private JComboBox<String> courseBox, unitBox;
    private JTextField titleField;
    private JTextArea contentArea;

    public PostAnnouncementsWindow(DatabaseOperations db, String lecturerId) {
        this.db = db;
        this.lecturerId = lecturerId;

        setTitle("Post Announcement - Lecturer " + lecturerId);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        FrameUtil.setFrameIcon(this);

        // -------- TOP PANEL --------
        JPanel topPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        topPanel.add(new JLabel("Select Course:"));
        courseBox = new JComboBox<>(getCoursesFromLecturer());
        topPanel.add(courseBox);

        topPanel.add(new JLabel("Select Course Unit:"));
        unitBox = new JComboBox<>();
        topPanel.add(unitBox);

        topPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        topPanel.add(titleField);

        add(topPanel, BorderLayout.NORTH);

        // -------- CONTENT AREA --------
        contentArea = new JTextArea(10, 40);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        add(new JScrollPane(contentArea), BorderLayout.CENTER);

        // -------- BUTTONS --------
        JButton postBtn = new JButton("Post Announcement");
        JButton backBtn = new JButton("Back");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(postBtn);
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // -------- ACTIONS --------
        courseBox.addActionListener(e -> loadUnits());
        postBtn.addActionListener(e -> postAnnouncement());
        backBtn.addActionListener(e -> goBack());

        setVisible(true);
    }

    private String[] getCoursesFromLecturer() {
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT courses FROM lecturers WHERE lecturer_id = ?")) {
            ps.setString(1, lecturerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("courses").split(",\\s*");
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.closeConnection();
        }
        return new String[]{"No courses found"};
    }

    private void loadUnits() {
        unitBox.removeAllItems();
        String course = (String) courseBox.getSelectedItem();
        if (course == null) return;

        String query = """
                SELECT cu.unit_name
                FROM course_units cu
                JOIN courses c ON cu.course_id = c.id
                WHERE c.course_name = ?
                """;
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, course);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) unitBox.addItem(rs.getString("unit_name"));
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.closeConnection();
        }
    }

    private void postAnnouncement() {
        String course = (String) courseBox.getSelectedItem();
        String unit = (String) unitBox.getSelectedItem();
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();

        if (course == null || course.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a course first!");
            return;
        }
        if (unit == null || unit.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a course unit!");
            return;
        }
        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both title and content!");
            return;
        }

        String query = """
                INSERT INTO announcements (lecturer_id, course, title, content, course_unit, date_created)
                VALUES (?, ?, ?, ?, ?, NOW())
                """;
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, lecturerId);
            ps.setString(2, course);
            ps.setString(3, title);
            ps.setString(4, content);
            ps.setString(5, unit);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Announcement posted successfully!");
            titleField.setText("");
            contentArea.setText("");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error posting announcement: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    private void goBack() {
        new LecturerDashboard("Lecturer", lecturerId).setVisible(true);
        dispose();
    }
}
