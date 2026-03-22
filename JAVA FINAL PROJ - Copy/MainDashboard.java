import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    public MainDashboard() {

        setTitle("Smart Campus Management System (SCMS)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        FrameUtil.setFrameIcon(this);
        // Add header
        add(Header.createHeader(), BorderLayout.NORTH);

        // Main body
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 40, 20, 40);

        JButton studentBtn = createAccessButton("Student Portal");
        JButton lecturerBtn = createAccessButton("Lecturer Portal");
        JButton adminBtn = createAccessButton("Admin Portal");

        // Actions to open respective modules
        studentBtn.addActionListener(e -> openStudentModule());
        lecturerBtn.addActionListener(e -> openLecturerModule());
        adminBtn.addActionListener(e -> openAdminModule());

        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(studentBtn, gbc);
        gbc.gridx = 1;
        mainPanel.add(lecturerBtn, gbc);
        gbc.gridx = 2;
        mainPanel.add(adminBtn, gbc);

        add(mainPanel, BorderLayout.CENTER);

        setSize(900, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createAccessButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(200, 80));
        btn.setBackground(new Color(25, 55, 109));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void openStudentModule() {
       new LoginForm().setVisible(true);
       dispose();
    }

    private void openLecturerModule() {
        new LecturerLoginForm().setVisible(true);
        dispose();
    }

    private void openAdminModule() {
        new AdminLoginWindow().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainDashboard::new);
    }
}
