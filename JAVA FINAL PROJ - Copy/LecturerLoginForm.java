import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LecturerLoginForm extends JFrame {
    private JTextField emailField, idField;
    private JButton loginButton, registerButton, backButton;
    private final DatabaseOperations db; 

    public LecturerLoginForm() {
        this.db = new MySQLDatabase(); 

        setTitle("Lecturer Login");
        setSize(450, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        FrameUtil.setFrameIcon(this);

        // ===== Header =====
        JLabel title = new JLabel("Lecturer Login Portal", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(20, 60, 120));
        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

// ===== Form Fields =====
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Lecturer ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(20);
        formPanel.add(idField, gbc);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        backButton = new JButton("Back to Dashboard");
        buttonPanel.add(registerButton);
        buttonPanel.add(loginButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // ===== Button Actions =====
        registerButton.addActionListener(e -> {
            dispose();
            new LecturerRegistrationForm().setVisible(true);
        });
        loginButton.addActionListener(e -> loginLecturer());
        backButton.addActionListener(e -> {
            new MainDashboard().setVisible(true);
            dispose();
        });

        setVisible(true);
    }

    private void loginLecturer() {
        String email = emailField.getText().trim();
        String lecturerId = idField.getText().trim();

        if (email.isEmpty() || lecturerId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        try {
            db.connect(); // connect once
            String sql = "SELECT * FROM lecturers WHERE email = ? AND lecturer_id = ?";
            ResultSet rs = db.fetchData(sql, email, lecturerId);

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                dispose();
                new LecturerDashboard(rs.getString("name"), lecturerId).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
            }

            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            db.closeConnection(); // close safely
        }
    }

}
