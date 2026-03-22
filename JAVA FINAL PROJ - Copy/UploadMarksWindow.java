import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class UploadMarksWindow extends JFrame {
    private final DatabaseOperations db;
    private final String lecturerId;
    private JComboBox<String> courseBox, unitBox;
    private JTable marksTable;
    private DefaultTableModel model;

    public UploadMarksWindow(DatabaseOperations db, String lecturerId) {
        this.db = db;
        this.lecturerId = lecturerId;

        setTitle("Upload Marks - Lecturer " + lecturerId);
        setSize(700, 500);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        FrameUtil.setFrameIcon(this);

        // -------- TOP PANEL --------
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        topPanel.add(new JLabel("Select Course:"));
        courseBox = new JComboBox<>(getCoursesFromLecturer());
        topPanel.add(courseBox);

        topPanel.add(new JLabel("Select Course Unit:"));
        unitBox = new JComboBox<>();
        topPanel.add(unitBox);

        add(topPanel, BorderLayout.NORTH);

        // -------- TABLE --------
        model = new DefaultTableModel(new Object[]{"Reg No", "Name", "Marks"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2; // Only Marks column editable
            }
        };
        marksTable = new JTable(model);
        add(new JScrollPane(marksTable), BorderLayout.CENTER);

        // -------- BUTTON PANEL --------
        JButton loadBtn = new JButton("Load Students");
        JButton saveBtn = new JButton("Save Marks");
        JButton backBtn = new JButton("Back");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(loadBtn);
        bottomPanel.add(saveBtn);
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // -------- ACTIONS --------
        courseBox.addActionListener(e -> loadUnits());
        loadBtn.addActionListener(e -> loadStudents());
        saveBtn.addActionListener(e -> saveMarks());
        backBtn.addActionListener(e -> goBack());

        setVisible(true);
    }

    private String[] getCoursesFromLecturer() {
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT courses FROM lecturers WHERE lecturer_id = ?")) {
            ps.setString(1, lecturerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("courses").split(",\\s*");
            rs.close();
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
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.closeConnection();
        }
    }

    private void loadStudents() {
        model.setRowCount(0);
        String course = (String) courseBox.getSelectedItem();
        if (course == null) return;

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT regNo, name FROM registered_students WHERE course = ?")) {
            ps.setString(1, course);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString("regNo"), rs.getString("name"), ""});
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    private void saveMarks() {
        if (marksTable.isEditing()) marksTable.getCellEditor().stopCellEditing();
        String unit = (String) unitBox.getSelectedItem();
        if (unit == null || unit.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a course unit first!");
            return;
        }

        String insertQuery = """
            INSERT INTO student_marks (regNo, course_unit, marks, grade, lecturer_id)
            VALUES (?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE marks = VALUES(marks), grade = VALUES(grade)
        """;

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(insertQuery)) {

            boolean hasValidMarks = false;
            for (int i = 0; i < model.getRowCount(); i++) {
                String regNo = (String) model.getValueAt(i, 0);
                Object marksObj = model.getValueAt(i, 2);
                if (marksObj == null || marksObj.toString().trim().isEmpty()) continue;

                int marks;
                try {
                    marks = Integer.parseInt(marksObj.toString().trim());
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid marks for student " + regNo);
                    return;
                }
                if (marks < 0 || marks > 100) {
                    JOptionPane.showMessageDialog(this, "Marks must be 0-100 for " + regNo);
                    return;
                }

                String grade = GradeCalculator.getGrade(marks);

                ps.setString(1, regNo);
                ps.setString(2, unit);
                ps.setInt(3, marks);
                ps.setString(4, grade);
                ps.setString(5, lecturerId);
                ps.addBatch();
                hasValidMarks = true;
            }

            if (!hasValidMarks) {
                JOptionPane.showMessageDialog(this, "No valid marks entered!");
                return;
            }

            ps.executeBatch();
            JOptionPane.showMessageDialog(this, "Marks saved successfully!");
            LoggerUtil.log(lecturerId, "Lecturer", "Uploaded marks for unit: " + unit);

            // Clear Marks column
            for (int i = 0; i < model.getRowCount(); i++) model.setValueAt("", i, 2);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error saving marks: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    private void goBack() {
     new LecturerDashboard("Lecturer", lecturerId).setVisible(true);

        dispose();
    }
}
