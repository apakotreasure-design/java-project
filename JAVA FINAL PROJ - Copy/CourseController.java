
import model.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class CourseController {
    private final DatabaseOperations db;

    public CourseController(DatabaseOperations db) {
        this.db = db;
    }

    
     // Fetch all courses with their course units.
     
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        try {
            db.connect();

            // 1. Fetch all courses
            ResultSet rsCourses = db.fetchData("SELECT * FROM courses ORDER BY course_name");
            while (rsCourses.next()) {
                int courseId = rsCourses.getInt("id");
                String courseName = rsCourses.getString("course_name");

                Course course = new Course(courseId, courseName);

                // 2. Fetch units for this course
                ResultSet rsUnits = db.fetchData(
                        "SELECT * FROM course_units WHERE course_id = ? ORDER BY unit_name", courseId);

                while (rsUnits.next()) {
                    int unitId = rsUnits.getInt("id");
                    String unitName = rsUnits.getString("unit_name");
                    course.addCourseUnit(new Course.CourseUnit(unitId, unitName));
                }

                courses.add(course);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error loading courses: " + ex.getMessage());
        } finally {
            db.closeConnection();
        }
        return courses;
    }

    
     //Fetch just course names (useful for checkboxes or dropdowns)
     
    public List<String> getCourseNames() {
        List<String> names = new ArrayList<>();
        for (Course c : getAllCourses()) {
            names.add(c.getCourseName());
        }
        return names;
    }
}
