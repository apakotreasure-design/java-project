import model.Admin;
import javax.swing.*;
import java.sql.SQLException;

public class AdminController {
    private final DatabaseOperations db;

    public AdminController(DatabaseOperations db) {
        this.db = db;
    }

    // Authenticate admin
    public boolean login(String username, String password) {
        try {
            db.connect();
            String query = "SELECT * FROM admin WHERE username=? AND password=?";
            var rs = db.fetchData(query, username, password);

            if (rs.next()) {
                return true; // valid login
            } else {
                return false; // invalid login
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Login error: " + ex.getMessage());
            return false;
        } finally {
            db.closeConnection();
        }
    }

    // Fetch Admin object by username
    public Admin getAdminByUsername(String username) {
        Admin admin = null;
        try {
            db.connect();
            String query = "SELECT * FROM admin WHERE username=?";
            var rs = db.fetchData(query, username);
            if (rs.next()) {
                admin = new Admin(rs.getString("username"), "", 
                                  String.valueOf(rs.getInt("id")), 
                                  rs.getString("username"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        } finally {
            db.closeConnection();
        }
        return admin;
    }
}
