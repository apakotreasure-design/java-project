import javax.swing.*;
import java.awt.*;
public class AdminDashboard extends JFrame {
       private final DatabaseOperations db; //Use the databse interface type

    public AdminDashboard() {
        this.db = new MySQLDatabase(); 
        db.connect();
        
        setTitle("Admin Dashboard");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
       FrameUtil.setFrameIcon(this); // just one line



        // ===== HEADER PANEL =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 118, 210));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

         // Add header
        add(Header.createHeader(), BorderLayout.NORTH);
        JLabel titleLabel = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // ===== MAIN PANEL =====
        JPanel panel = new JPanel(new GridLayout(5, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 150, 40, 150));
        panel.setBackground(Color.WHITE);

        JButton manageUsersBtn = new JButton("Manage Users");
        JButton reportsBtn = new JButton("View Reports");
        JButton paymentsBtn = new JButton("Monitor Payments");
        JButton logsBtn = new JButton("View System Logs");
        JButton logoutBtn = new JButton("Logout");

        Font btnFont = new Font("Segoe UI", Font.BOLD, 16);
        for (JButton b : new JButton[]{manageUsersBtn, reportsBtn, paymentsBtn, logsBtn, logoutBtn}) {
            b.setFont(btnFont);
            b.setFocusPainted(false);
            b.setBackground(new Color(66, 133, 244));
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            panel.add(b);
        }

        add(panel, BorderLayout.CENTER);

        // ===== BUTTON ACTIONS =====
        manageUsersBtn.addActionListener(e -> {
            new ManageUsersWindow().setVisible(true);
            dispose();
        });

        logsBtn.addActionListener(e -> {
            new SystemLogsWindow(db).setVisible(true);
            dispose();
        });

        paymentsBtn.addActionListener(e -> {
            new MonitorPaymentsWindow(db).setVisible(true);
            dispose();
        });

        reportsBtn.addActionListener(e -> {
            new AdminReportsWindow().setVisible(true);
            dispose();
        });

        logoutBtn.addActionListener(e -> {
            new AdminLoginWindow().setVisible(true);
            dispose();
        });
    }

}
