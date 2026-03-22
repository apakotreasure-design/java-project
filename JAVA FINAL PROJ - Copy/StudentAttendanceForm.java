import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;

public class StudentAttendanceForm extends JFrame {
    private JTextField regNoField, codeField;
    private JButton submitBtn;
    private final DatabaseOperations db = new MySQLDatabase(); 

    public StudentAttendanceForm() {
        setTitle("Register Attendance");
        setSize(400, 220);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 8, 8));

        add(new JLabel("Reg No:"));
        regNoField = new JTextField();
        add(regNoField);

        add(new JLabel("Attendance Code (9 digits):"));
        codeField = new JTextField();
        add(codeField);

        submitBtn = new JButton("Submit");
        add(new JLabel());
        add(submitBtn);

        submitBtn.addActionListener(e -> submitAttendance());

        setVisible(true);
    }

    private void submitAttendance() {
        String regNo = regNoField.getText().trim();
        String code = codeField.getText().trim();

        if (regNo.isEmpty() || code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields.");
            return;
        }
        if (!code.matches("\\d{9}")) {
            JOptionPane.showMessageDialog(this, "Code must be 9 digits.");
            return;
        }

        try (Connection conn = db.connect()) {
            // Verify student exists
            String sQ = "SELECT * FROM registered_students WHERE regNo = ?";
            try (PreparedStatement sps = conn.prepareStatement(sQ)) {
                sps.setString(1, regNo);
                try (ResultSet srs = sps.executeQuery()) {
                    if (!srs.next()) {
                        JOptionPane.showMessageDialog(this, "Student not found.");
                        return;
                    }
                }
            }

            // Find session by code and check expiry
            String sessQ = "SELECT id, expires_at FROM attendance_sessions WHERE attendance_code = ?";
            int sessionId = -1;
            Timestamp expires = null;
            try (PreparedStatement ps = conn.prepareStatement(sessQ)) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(this, "Attendance code not found.");
                        return;
                    }
                    sessionId = rs.getInt("id");
                    expires = rs.getTimestamp("expires_at");
                }
            }
            if (expires.toLocalDateTime().isBefore(LocalDateTime.now())) {
                JOptionPane.showMessageDialog(this, "This attendance code has expired.");
                return;
            }

            // Prevent duplicate registration
            String dupQ = "SELECT 1 FROM attendance_registrations WHERE attendance_id = ? AND regNo = ?";
            try (PreparedStatement dps = conn.prepareStatement(dupQ)) {
                dps.setInt(1, sessionId);
                dps.setString(2, regNo);
                try (ResultSet dr = dps.executeQuery()) {
                    if (dr.next()) {
                        JOptionPane.showMessageDialog(this, "You already registered attendance for this session.");
                        return;
                    }
                }
            }

            // Insert registration
            String ins = "INSERT INTO attendance_registrations(attendance_id, regNo, registered_at) VALUES (?, ?, ?)";
            try (PreparedStatement ips = conn.prepareStatement(ins)) {
                ips.setInt(1, sessionId);
                ips.setString(2, regNo);
                ips.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                ips.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Attendance recorded. Thank you.");
            LoggerUtil.log(regNo, "Student", "Marked attendance for code: " + code);

            regNoField.setText("");
            codeField.setText("");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            db.closeConnection();
        }
    }

}
