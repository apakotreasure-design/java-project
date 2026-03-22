import javax.swing.*;

import model.Admin;

import java.awt.*;

public class AdminLoginWindow extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public AdminLoginWindow() {
        setTitle("Admin Login");
        setSize(450, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));
        FrameUtil.setFrameIcon(this); 

        // ===== Header =====
        JLabel title = new JLabel("Admin Login Portal", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(20, 60, 120));
        add(title, BorderLayout.NORTH);

        // ===== Form Panel =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        add(formPanel, BorderLayout.CENTER);

        // ===== Buttons =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton loginBtn = new JButton("Login");
        JButton cancelBtn = new JButton("Cancel");

        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(30, 144, 255));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);

        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelBtn.setBackground(new Color(200, 200, 200));
        cancelBtn.setFocusPainted(false);

        buttonPanel.add(loginBtn);
        buttonPanel.add(cancelBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // ===== Event Listeners =====
        loginBtn.addActionListener(e -> login());
        cancelBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    // ---------------- Login using DatabaseOperations ----------------
    private void login() {
    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());

    AdminController controller = new AdminController(new MySQLDatabase());

    if (controller.login(username, password)) {
        JOptionPane.showMessageDialog(this, "Login successful!");
        LoggerUtil.log(username, "Admin", "Logged into the system.");

        Admin admin = controller.getAdminByUsername(username);
        new AdminDashboard().setVisible(true); 
        dispose();
    } else {
        JOptionPane.showMessageDialog(this, "Invalid username or password!");
    }
}

}
