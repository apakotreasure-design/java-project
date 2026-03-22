import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Random;

public class CreateAttendance extends JFrame {
    private JComboBox<String> courseUnitDropdown;
    private JLabel codeLabel;
    private String lecturerId;
    private final DatabaseOperations db;
    public CreateAttendance(String lecturerId) {
        this.lecturerId = lecturerId;
        this.db = new MySQLDatabase(); 
        db.connect(); // establish connection once

        setTitle("Create Attendance");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(5, 1, 10, 10));
        FrameUtil.setFrameIcon(this);
        
        courseUnitDropdown = new JComboBox<>();
        loadCourseUnits();

        JButton generateButton = new JButton("Generate Attendance Code");
        JButton viewButton = new JButton("View Attendance List");
        codeLabel = new JLabel("Attendance Code: Not generated yet", SwingConstants.CENTER);

        generateButton.addActionListener(e -> generateAttendanceCode());
        viewButton.addActionListener(e -> viewAttendance());

        add(new JLabel("Select Course Unit:", SwingConstants.CENTER));
        add(courseUnitDropdown);
        add(generateButton);
        add(codeLabel);
        add(viewButton);

        setVisible(true);
    }

    private void loadCourseUnits() {
        try (ResultSet rs = db.fetchData("SELECT unit_name FROM course_units")) {
            while (rs.next()) {
                courseUnitDropdown.addItem(rs.getString("unit_name"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading course units: " + ex.getMessage());
        }
    }

    private void generateAttendanceCode() {
        String courseUnit = (String) courseUnitDropdown.getSelectedItem();
        if (courseUnit == null) {
            JOptionPane.showMessageDialog(this, "Please select a course unit!");
            return;
        }

        String code = String.format("%09d", new Random().nextInt(999999999));
        codeLabel.setText("Attendance Code: " + code);

        try {
            int rows = db.insertData(
                "INSERT INTO attendance_sessions(attendance_code, lecturer_id, course, created_at, expires_at) VALUES (?, ?, ?, ?, ?)",
                code,
                lecturerId,
                courseUnit,
                Timestamp.valueOf(LocalDateTime.now()),
                Timestamp.valueOf(LocalDateTime.now().plusMinutes(30))
            );

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Attendance code generated successfully!");
                LoggerUtil.log(lecturerId, "Lecturer", "Generated attendance code for: " + courseUnit);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error generating attendance: " + ex.getMessage());
        }
    }

    private void viewAttendance() {
        new ViewAttendanceWindow(lecturerId);
    }

    @Override
    public void dispose() {
        super.dispose();
        db.closeConnection(); 
    }

}
