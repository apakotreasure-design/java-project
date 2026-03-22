package model;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private int id;
    private String courseName;
    private List<CourseUnit> courseUnits; // A course has many units

    // Constructor
    public Course(int id, String courseName) {
        this.id = id;
        this.courseName = courseName;
        this.courseUnits = new ArrayList<>();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public String getCourseName() {
        return courseName;
    }

    public List<CourseUnit> getCourseUnits() {
        return courseUnits;
    }

    public void setCourseUnits(List<CourseUnit> courseUnits) {
        this.courseUnits = courseUnits;
    }

    // Add a single unit to this course
    public void addCourseUnit(CourseUnit unit) {
        if (unit != null) {
            this.courseUnits.add(unit);
        }
    }

    @Override
    public String toString() {
        return courseName;
    }

    // ===== Inner Class for CourseUnit =====
    public static class CourseUnit {
        private int id;
        private String unitName;

        public CourseUnit(int id, String unitName) {
            this.id = id;
            this.unitName = unitName;
        }

        public int getId() {
            return id;
        }

        public String getUnitName() {
            return unitName;
        }

        @Override
        public String toString() {
            return unitName;
        }
    }
}
