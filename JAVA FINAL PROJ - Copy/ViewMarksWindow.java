import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewMarksWindow extends JFrame {
    private String regNo;
    private final DatabaseOperations db;

    public ViewMarksWindow(String regNo, DatabaseOperations db) {
        this.regNo = regNo;
        this.db = db;

        setTitle("My Marks - " + regNo);
        setSize(600, 400);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        FrameUtil.setFrameIcon(this);

        // Table with grade column
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Course Unit", "Marks", "Grade"}, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Load marks from DB
        try (Connection conn = db.connect()) {
            String query = "SELECT course_unit, marks, grade FROM student_marks WHERE regNo = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, regNo);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String course = rs.getString("course_unit");
                int marks = rs.getInt("marks");
                String grade = rs.getString("grade");

                if (grade == null || grade.isEmpty()) grade = "N/A";

                model.addRow(new Object[]{course, marks, grade});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading marks: " + e.getMessage());
        } 

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> goBack());
        add(backBtn, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void goBack() {
        // Navigate back to Student Dashboard with the same db object
        new StudentDashboard("Student", regNo, "", db).setVisible(true);
        dispose();
    }
}
