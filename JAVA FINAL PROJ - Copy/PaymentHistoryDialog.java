import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PaymentHistoryDialog extends JDialog {
    private final DatabaseOperations db;

    public PaymentHistoryDialog(JFrame parent, String regNo, String paycode, DatabaseOperations db) {
        super(parent, "Payment History", true);
        this.db = db;

        setSize(650, 300);
        setLocationRelativeTo(parent);

        String[] columns = {"Payment Date", "Amount Paid", "Total Paid", "Remaining Balance"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadPaymentHistory(regNo, paycode, model);

        setVisible(true);
    }

    private void loadPaymentHistory(String regNo, String paycode, DefaultTableModel model) {
        try (Connection conn = db.connect()) {
            String sql = "SELECT payment_date, amount_paid, total_paid, remaining_balance " +
                         "FROM student_payments WHERE regNo = ? OR paycode = ? ORDER BY payment_date DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, regNo);
                ps.setString(2, paycode);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Object[] row = {
                                rs.getDate("payment_date"),
                                rs.getDouble("amount_paid"),
                                rs.getDouble("total_paid"),
                                rs.getDouble("remaining_balance")
                        };
                        model.addRow(row);
                    }
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No payment records found.");
                dispose();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }
}
