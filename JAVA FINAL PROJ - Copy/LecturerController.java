import javax.swing.*;
import model.Lecturer;
import java.sql.SQLException;
import java.util.List;

public class LecturerController {
    private final DatabaseOperations db;
private final CourseController courseController;
    public LecturerController(DatabaseOperations db) {
        this.db = db;
        this.courseController = new CourseController(db);
    }

    // Register a lecturer in the database
    public void registerLecturer(Lecturer lecturer) {
        try {
            db.connect();

            // Check if email or telephone already exists
            String checkQuery = "SELECT * FROM lecturers WHERE email = ? OR telephone = ?";
            if (db.fetchData(checkQuery, lecturer.getEmail(), lecturer.getTelephone()).next()) {
                JOptionPane.showMessageDialog(null, "Email or telephone already registered.");
                return;
            }

            // Convert selected courses to comma-separated string
            String coursesJoined = String.join(", ", lecturer.getCourses());

            // Insert lecturer into database
            String insertQuery = "INSERT INTO lecturers(lecturer_id, name, email, telephone, courses) VALUES (?, ?, ?, ?, ?)";
            db.insertData(insertQuery, lecturer.getLecturerId(), lecturer.getName(),
                    lecturer.getEmail(), lecturer.getTelephone(), coursesJoined);

            JOptionPane.showMessageDialog(null, "Lecturer registered successfully! ID: " + lecturer.getLecturerId());
           LoggerUtil.log("Registered new lecturer: " + lecturer.getName(),"Lecturer","LECTURER_REGISTRATION");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Registration failed: " + ex.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    // Fetch courses from the database for checkbox display
    public List<String> getCourses() {
        List<String> courses = new java.util.ArrayList<>();
        try {
            db.connect();
            String query = "SELECT course_name FROM courses";
            java.sql.ResultSet rs = db.fetchData(query);
            while (rs.next()) {
                courses.add(rs.getString("course_name"));
            }
            rs.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error loading courses: " + ex.getMessage());
        } finally {
            db.closeConnection();
        }
        return courses;
    }
    public CourseController getCourseController() {
    return courseController;
}
}
