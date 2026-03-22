
import model.Student;
import javax.swing.*;
import java.sql.SQLException;

public class StudentController {
    private final DatabaseOperations db;

    public StudentController(DatabaseOperations db) {
        this.db = db;
    }

    public void registerStudent(Student student) {
        String query = "INSERT INTO registered_students(paycode,Name, regNo, course) VALUES (?, ?, ?, ?)";
System.out.println("Paycode: '" + student.getPaycode() + "', length: " + student.getPaycode().length());

        try {
            db.connect();
            db.insertData(query, student.getPaycode(), student.getName(), student.getRegNo(), student.getCourse());


            JOptionPane.showMessageDialog(null, "Student registered successfully!");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Registration failed: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }
}
