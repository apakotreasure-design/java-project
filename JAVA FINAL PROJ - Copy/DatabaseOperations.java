import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public interface DatabaseOperations {
    Connection connect();
    int insertData(String query, Object... params) throws SQLException;
    ResultSet fetchData(String query, Object... params) throws SQLException;
    void closeConnection();
}
