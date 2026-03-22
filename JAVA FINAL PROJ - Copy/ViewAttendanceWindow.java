import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class ViewAttendanceWindow extends JFrame {
    private final String lecturerId;
    private JComboBox<String> courseBox, codeBox;
    private JTable studentTable;
    private final DatabaseOperations db = new MySQLDatabase(); 

    public ViewAttendanceWindow(String lecturerId) {
        this.lecturerId = lecturerId;
        setTitle("View Attendance - Lecturer " + lecturerId);
        setSize(600, 400);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // ---------- TOP PANEL ----------
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        topPanel.add(new JLabel("Select Course Unit:"));
        courseBox = new JComboBox<>(getCourseUnitsForLecturer());
        topPanel.add(courseBox);

        topPanel.add(new JLabel("Select Attendance Code:"));
        codeBox = new JComboBox<>();
        topPanel.add(codeBox);
        add(topPanel, BorderLayout.NORTH);

        // ---------- TABLE ----------
        studentTable = new JTable(new DefaultTableModel(new Object[]{"Reg No", "Name", "Marked At"}, 0));
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // ---------- BUTTON ----------
        JButton viewBtn = new JButton("View Attendance");
        JButton backBtn = new JButton("Back");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(viewBtn);
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // ---------- ACTIONS ----------
        courseBox.addActionListener(e -> loadAttendanceCodes());
        viewBtn.addActionListener(e -> loadStudents());
        backBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    private String[] getCourseUnitsForLecturer() {
        ArrayList<String> list = new ArrayList<>();
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT DISTINCT course FROM attendance_sessions WHERE lecturer_id = ?")) {
            ps.setString(1, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getString("course"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.closeConnection();
        }
        return list.isEmpty() ? new String[]{"No course units found"} : list.toArray(new String[0]);
    }

    private void loadAttendanceCodes() {
        codeBox.removeAllItems();
        String courseUnit = (String) courseBox.getSelectedItem();
        if (courseUnit == null || courseUnit.equals("No course units found")) return;

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT attendance_code FROM attendance_sessions WHERE course = ? AND lecturer_id = ?")) {
            ps.setString(1, courseUnit);
            ps.setString(2, lecturerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) codeBox.addItem(rs.getString("attendance_code"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.closeConnection();
        }
    }

    private void loadStudents() {
        String code = (String) codeBox.getSelectedItem();
        DefaultTableModel model = (DefaultTableModel) studentTable.getModel();
        model.setRowCount(0);

        if (code == null || code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No attendance code selected!");
            return;
        }

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("""
                     SELECT rs.regNo, rs.name, ar.registered_at
                     FROM attendance_registrations ar
                     JOIN registered_students rs ON ar.regNo = rs.regNo
                     JOIN attendance_sessions s ON ar.attendance_id = s.id
                     WHERE s.attendance_code = ?
                     """)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("regNo"),
                            rs.getString("name"),
                            rs.getTimestamp("registered_at")
                    });
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No students have registered for this session yet.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading attendance: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }

}
