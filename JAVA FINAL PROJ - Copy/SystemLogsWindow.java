import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SystemLogsWindow extends JFrame {
    private final DatabaseOperations db;
    private JTable logsTable;
    private DefaultTableModel logsModel;
    private JTextField searchField;
    private JComboBox<String> roleFilter;

    public SystemLogsWindow(DatabaseOperations db) {
        this.db = db;

        setTitle("System Logs");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Top Panel: Search and Filter ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        roleFilter = new JComboBox<>(new String[]{"All", "Admin", "Lecturer", "Student"});
        JButton backBtn = new JButton("Back to Dashboard");
        JButton deleteSelectedBtn = new JButton("Delete Selected");
        JButton deleteAllBtn = new JButton("Delete All Logs");

        topPanel.add(new JLabel("Search by Username:"));
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(new JLabel("Filter by Role:"));
        topPanel.add(roleFilter);
        topPanel.add(backBtn);

        bottomPanel.add(deleteSelectedBtn);
        bottomPanel.add(deleteAllBtn);

        add(topPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Table with ID column (hidden) ---
        logsModel = new DefaultTableModel(new Object[]{"ID", "Username", "Role", "Action", "Timestamp"}, 0);
        logsTable = new JTable(logsModel);
        add(new JScrollPane(logsTable), BorderLayout.CENTER);

        // Hide ID column
        logsTable.getColumnModel().getColumn(0).setMinWidth(0);
        logsTable.getColumnModel().getColumn(0).setMaxWidth(0);
        logsTable.getColumnModel().getColumn(0).setWidth(0);

        // --- Load Logs Initially ---
        loadLogs("", "All");

        // --- Event Listeners ---
        searchBtn.addActionListener(e -> loadLogs(searchField.getText().trim(),
                (String) roleFilter.getSelectedItem()));

        roleFilter.addActionListener(e -> loadLogs(searchField.getText().trim(),
                (String) roleFilter.getSelectedItem()));

        backBtn.addActionListener(e -> {
            dispose();
            new AdminDashboard().setVisible(true); 
        });

        deleteSelectedBtn.addActionListener(e -> deleteSelectedLogs());
        deleteAllBtn.addActionListener(e -> deleteAllLogs());
    }

    private void loadLogs(String keyword, String role) {
        logsModel.setRowCount(0);
        String query = "SELECT id, username, role, action, timestamp FROM system_logs WHERE 1=1";

        if (keyword != null && !keyword.isEmpty()) query += " AND username LIKE ?";
        if (role != null && !"All".equals(role)) query += " AND role = ?";
        query += " ORDER BY timestamp DESC";

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            int paramIndex = 1;
            if (keyword != null && !keyword.isEmpty()) ps.setString(paramIndex++, "%" + keyword + "%");
            if (role != null && !"All".equals(role)) ps.setString(paramIndex++, role);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                logsModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("action"),
                        rs.getString("timestamp")
                });
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading logs: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    private void deleteSelectedLogs() {
        int[] selectedRows = logsTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Select at least one log to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the selected log(s)?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = db.connect()) {
            conn.setAutoCommit(false);
            String deleteQuery = "DELETE FROM system_logs WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteQuery)) {
                for (int row : selectedRows) {
                    Object idObj = logsModel.getValueAt(row, 0);
                    if (idObj == null) continue;
                    int id = Integer.parseInt(idObj.toString().trim());
                    ps.setInt(1, id);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
            JOptionPane.showMessageDialog(this, "Selected log(s) deleted successfully!");
            loadLogs("", "All");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting logs: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    private void deleteAllLogs() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete ALL logs?",
                "Confirm Delete All", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = db.connect();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM system_logs");
            JOptionPane.showMessageDialog(this, "All logs cleared successfully!");
            loadLogs("", "All");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting all logs: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }
}
