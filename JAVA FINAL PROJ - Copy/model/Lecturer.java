package model;

import java.util.List;

public class Lecturer extends Person {
    private String lecturerId;
    private String telephone;
    private List<String> courses;

    public Lecturer(String name, String email, String lecturerId, String telephone, List<String> courses) {
        super(name, email);
        this.lecturerId = lecturerId;
        this.telephone = telephone;
        this.courses = courses;
    }

    public String getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(String lecturerId) {
        this.lecturerId = lecturerId;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public List<String> getCourses() {
        return courses;
    }

    public void setCourses(List<String> courses) {
        this.courses = courses;
    }

    @Override
    public String getRole() {
        return "Lecturer";
    }
}
