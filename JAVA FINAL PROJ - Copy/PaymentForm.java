import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PaymentForm extends JDialog {
    private JTextField amountField;
    private JButton payBtn, cancelBtn;

    private String studentName;
    private String regNo;
    private String paycode;
    private final int MAX_TUITION = 4400000;
    private final DatabaseOperations db;

    public PaymentForm(String studentName, String regNo, String paycode, DatabaseOperations db) {
        this.studentName = studentName;
        this.regNo = regNo;
        this.paycode = paycode;
        this.db = db;

        setTitle("Make Tuition Payment - " + studentName);
        setSize(400, 200);
        setModal(true);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("Enter Amount to Pay:"));
        amountField = new JTextField();
        add(amountField);

        payBtn = new JButton("Pay");
        cancelBtn = new JButton("Cancel");
        add(payBtn);
        add(cancelBtn);

        payBtn.addActionListener(e -> makePayment());
        cancelBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void makePayment() {
        String amountText = amountField.getText().trim();

        if (!amountText.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric amount.");
            return;
        }

        int amount = Integer.parseInt(amountText);
        if (amount <= 0) {
            JOptionPane.showMessageDialog(this, "Amount must be greater than 0.");
            return;
        }

        try (Connection conn = db.connect()) {
            // 1. Get total paid so far
            String lastQuery = "SELECT total_paid FROM student_payments WHERE regNo = ? AND paycode = ? ORDER BY payment_date DESC LIMIT 1";
            PreparedStatement lastStmt = conn.prepareStatement(lastQuery);
            lastStmt.setString(1, regNo);
            lastStmt.setString(2, paycode);
            ResultSet lastRs = lastStmt.executeQuery();

            int totalPaidSoFar = 0;
            if (lastRs.next()) totalPaidSoFar = lastRs.getInt("total_paid");

            // 2. Validate max tuition
            if (totalPaidSoFar >= MAX_TUITION) {
                JOptionPane.showMessageDialog(this, "Full payment already completed!\nTotal Paid: UGX " + totalPaidSoFar);
                dispose();
                return;
            }

            if (totalPaidSoFar + amount > MAX_TUITION) {
                JOptionPane.showMessageDialog(this,
                        "Payment exceeds maximum tuition.\nRemaining balance: UGX " + (MAX_TUITION - totalPaidSoFar));
                return;
            }

            // 3. Insert new installment
            int newTotalPaid = totalPaidSoFar + amount;
            int remaining = MAX_TUITION - newTotalPaid;
            double percentagePaid = ((double) newTotalPaid / MAX_TUITION) * 100;

            String insertQuery = "INSERT INTO student_payments(name, regNo, paycode, amount_paid, total_paid, payment_date, remaining_balance) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(insertQuery);
            ps.setString(1, studentName);
            ps.setString(2, regNo);
            ps.setString(3, paycode);
            ps.setInt(4, amount);
            ps.setInt(5, newTotalPaid);
            ps.setDate(6, Date.valueOf(java.time.LocalDate.now()));
            ps.setInt(7, remaining);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Payment successful!\n" +
                            "Amount Paid: UGX " + amount + "\n" +
                            "Total Paid: UGX " + newTotalPaid + "\n" +
                            "Remaining Balance: UGX " + remaining + "\n" +
                            "Percentage Paid: " + String.format("%.2f", percentagePaid) + "%\n" +
                            "Payment Date: " + java.time.LocalDate.now());

            amountField.setText("");
            dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Payment failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
