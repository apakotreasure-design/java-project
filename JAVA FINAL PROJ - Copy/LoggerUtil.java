import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LoggerUtil {
    private static final DatabaseOperations db = new MySQLDatabase();

    public static void log(String username, String role, String action) {
        String query = "INSERT INTO system_logs (username, role, action) VALUES (?, ?, ?)";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, role);
            ps.setString(3, action);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Log insert failed: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }
}
