import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UpdateProfileForm extends JFrame {
    private String studentName;
    private String regNo;
    private String paycode;
    private final DatabaseOperations db;

    private JComboBox<String> fieldBox;
    private JTextField newValueField;
    private JLabel courseLabel;
    private JButton updateBtn, backBtn;

    public UpdateProfileForm(String studentName, String regNo, String paycode, DatabaseOperations db) {
        this.studentName = studentName;
        this.regNo = regNo;
        this.paycode = paycode;
        this.db = db;

        setTitle("Update Profile - " + studentName);
        setSize(450, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 10, 10));
        FrameUtil.setFrameIcon(this);

        add(new JLabel("Select Field to Update:"));
        fieldBox = new JComboBox<>(new String[]{"Name", "Paycode", "RegNo"});
        add(fieldBox);

        add(new JLabel("Enter New Value:"));
        newValueField = new JTextField();
        add(newValueField);

        add(new JLabel("Your Current Course:"));
        courseLabel = new JLabel(getCurrentCourse());
        courseLabel.setForeground(Color.BLUE);
        add(courseLabel);

        updateBtn = new JButton("Update");
        backBtn = new JButton("Back");
        add(updateBtn);
        add(backBtn);

        updateBtn.addActionListener(e -> updateField());
        backBtn.addActionListener(e -> goBack());

        setVisible(true);
    }

    private String getCurrentCourse() {
        try (Connection conn = db.connect()) {
            String query = "SELECT course FROM registered_students WHERE regNo = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, regNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("course");
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.closeConnection();
        }
        return "Unknown";
    }

    private void updateField() {
        String field = (String) fieldBox.getSelectedItem();
        String newValue = newValueField.getText().trim();

        // Validation
        switch (field) {
            case "Name" -> {
                if (!newValue.matches("^[A-Za-z]+\\s+[A-Za-z]+$")) {
                    JOptionPane.showMessageDialog(this, "Invalid name! Must have two words.");
                    return;
                }
            }
            case "Paycode" -> {
                if (!newValue.matches("^\\d{10}$")) {
                    JOptionPane.showMessageDialog(this, "Paycode must be exactly 10 digits.");
                    return;
                }
            }
            case "RegNo" -> {
                if (!newValue.matches("^\\d{2}/\\d/\\d{3}/[A-Z]/\\d{3}$")) {
                    JOptionPane.showMessageDialog(this, "RegNo format: 24/1/370/D/040");
                    return;
                }
            }
        }

        try (Connection conn = db.connect()) {
            // Check duplicates for RegNo or Paycode
            if (field.equals("RegNo") || field.equals("Paycode")) {
                String checkQuery = "SELECT * FROM registered_students WHERE " +
                        (field.equals("RegNo") ? "regNo" : "paycode") + " = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
                checkStmt.setString(1, newValue);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, field + " already exists! Choose a different value.");
                    return;
                }
            }

            String column = switch (field) {
                case "Name" -> "name";
                case "Paycode" -> "paycode";
                case "RegNo" -> "regNo";
                default -> "";
            };

            // Update registered_students
            String updateStudent = "UPDATE registered_students SET " + column + " = ? WHERE regNo = ?";
            PreparedStatement ps1 = conn.prepareStatement(updateStudent);
            ps1.setString(1, newValue);
            ps1.setString(2, regNo);
            ps1.executeUpdate();

            // Update student_login if Name or Paycode
            if (field.equals("Name") || field.equals("Paycode")) {
                String updateLogin = "UPDATE student_login SET " + column + " = ? WHERE paycode = ?";
                PreparedStatement ps2 = conn.prepareStatement(updateLogin);
                ps2.setString(1, newValue);
                ps2.setString(2, paycode);
                ps2.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, field + " updated successfully!");

            // Update local variables
            if (field.equals("Name")) studentName = newValue;
            if (field.equals("Paycode")) paycode = newValue;
            if (field.equals("RegNo")) regNo = newValue;

            goBack();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating profile: " + ex.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    private void goBack() {
        new StudentDashboard(studentName, regNo, paycode, db).setVisible(true);
        dispose();
    }
}
