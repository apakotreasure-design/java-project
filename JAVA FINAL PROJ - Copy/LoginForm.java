import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginForm extends JFrame {

    private JTextField nameField, paycodeField;
    private JButton loginButton, registerButton, backButton;

    private final DatabaseOperations db = new MySQLDatabase();

    public LoginForm() {
        setTitle("Student Login");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        FrameUtil.setFrameIcon(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("Student Login Portal", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(20, 60, 120));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);

        gbc.gridx = 1;
        nameField = new JTextField(18);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Paycode:"), gbc);

        gbc.gridx = 1;
        paycodeField = new JTextField(18);
        formPanel.add(paycodeField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        loginButton = new JButton("Login");
        registerButton = new JButton("Register Now");
        backButton = new JButton("Back to Dashboard");

        loginButton.setBackground(new Color(30, 144, 255));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        registerButton.setBackground(new Color(200, 200, 200));
        registerButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        registerButton.setFocusPainted(false);

        backButton.setBackground(new Color(220, 220, 220));
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backButton.setFocusPainted(false);

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // Events
        loginButton.addActionListener(e -> verifyLogin());
        registerButton.addActionListener(e -> {
            dispose();
            new RegistrationForm(db).setVisible(true);
        });
        backButton.addActionListener(e -> {
            new MainDashboard().setVisible(true);
            dispose();
        });

        setVisible(true);
    }

    private void verifyLogin() {
        String name = nameField.getText().trim();
        String paycode = paycodeField.getText().trim();

        if (name.isEmpty() || paycode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Name and Paycode.");
            return;
        }

        try (Connection conn = db.connect()) {
            String query = "SELECT Name, regNo, paycode FROM registered_students WHERE Name = ? AND paycode = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, paycode);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String studentName = rs.getString("Name");
                String regNo = rs.getString("regNo");
                String code = rs.getString("paycode");

                JOptionPane.showMessageDialog(this, "Login Successful!");
                LoggerUtil.log(studentName, "Student", "Logged into the system.");

                dispose();
                new StudentDashboard(studentName, regNo, code,db).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials. Try again.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.closeConnection();
        }
    }

}
