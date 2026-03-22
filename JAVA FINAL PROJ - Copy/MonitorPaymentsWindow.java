import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MonitorPaymentsWindow extends JFrame {

    private JTable paymentsTable;
    private JTextField searchField;
    private DefaultTableModel tableModel;
    private JLabel totalCollectedLabel, fullPaidLabel;
    private final DatabaseOperations db;

    public MonitorPaymentsWindow(DatabaseOperations db) {
        this.db = db;

        setTitle("Monitor Student Payments");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        FrameUtil.setFrameIcon(this);

        // Header label
        JLabel headerLabel = new JLabel("Monitor Student Payments", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        add(headerLabel, BorderLayout.NORTH);

        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 15, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 20));
        totalCollectedLabel = createStatLabel("Total Collected: UGX 0");
        fullPaidLabel = createStatLabel("Students Fully Paid: 0");
        statsPanel.add(totalCollectedLabel);
        statsPanel.add(fullPaidLabel);
        add(statsPanel, BorderLayout.BEFORE_FIRST_LINE);

        // Top panel (search + back)
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JButton backButton = new JButton("← Back to Dashboard");
        backButton.setBackground(new Color(220, 53, 69));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            dispose();
            new AdminDashboard().setVisible(true);
        });

        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(backButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.SOUTH);

        // Table setup
        String[] columns = {"RegNo", "Name", "Amount Paid", "Total Paid", "Remaining Balance", "Payment Date"};
        tableModel = new DefaultTableModel(columns, 0);
        paymentsTable = new JTable(tableModel);
        paymentsTable.setRowHeight(25);
        paymentsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(new JScrollPane(paymentsTable), BorderLayout.CENTER);

        // Load payments initially
        loadPayments("");
        updateStats();

        // Search action
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            loadPayments(keyword);
            updateStats();
        });
    }

    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(0, 102, 204));
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return label;
    }

    private void loadPayments(String keyword) {
        tableModel.setRowCount(0);
        String query = "SELECT regNo, name, amount_paid, total_paid, remaining_balance, payment_date " +
                       "FROM student_payments WHERE regNo LIKE ? OR name LIKE ? ORDER BY payment_date DESC";

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                        rs.getString("regNo"),
                        rs.getString("name"),
                        rs.getDouble("amount_paid"),
                        rs.getInt("total_paid"),
                        rs.getDouble("remaining_balance"),
                        rs.getTimestamp("payment_date").toString().substring(0, 10)
                };
                tableModel.addRow(row);
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading payments: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            db.closeConnection();
        }
    }

    private void updateStats() {
        String totalQuery = "SELECT SUM(amount_paid) AS total_collected FROM student_payments";
        String fullPaidQuery = "SELECT COUNT(DISTINCT regNo) AS fully_paid FROM student_payments WHERE total_paid >= 4400000";

        try (Connection conn = db.connect();
             Statement stmt = conn.createStatement()) {

            ResultSet rs1 = stmt.executeQuery(totalQuery);
            if (rs1.next()) {
                double total = rs1.getDouble("total_collected");
                totalCollectedLabel.setText("Total Collected: UGX " + String.format("%,.0f", total));
            }

            ResultSet rs2 = stmt.executeQuery(fullPaidQuery);
            if (rs2.next()) {
                int fullyPaid = rs2.getInt("fully_paid");
                fullPaidLabel.setText("Students Tally at Full pay: " + fullyPaid);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error calculating stats: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            db.closeConnection();
        }
    }
}
