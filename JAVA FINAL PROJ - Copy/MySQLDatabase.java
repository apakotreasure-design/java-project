
import java.sql.*;
public class MySQLDatabase implements DatabaseOperations {
    private Connection conn;

    @Override
    public Connection connect() {
        try {
            String url = "jdbc:mysql://localhost:3306/scms";
            String user = "root"; 
            String password = "";
            conn = DriverManager.getConnection(url, user, password);
            System.out.println("Database connected successfully.");
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
        return conn;
    }

    @Override
    public int insertData(String query, Object... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        }
    }

    @Override
    public ResultSet fetchData(String query, Object... params) throws SQLException {
        if (conn == null || conn.isClosed()) {
            connect();
        }
        PreparedStatement ps = conn.prepareStatement(query);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps.executeQuery(); 
    }

    @Override
    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
 

}
