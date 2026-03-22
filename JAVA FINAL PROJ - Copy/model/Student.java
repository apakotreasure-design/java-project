package model;

public class Student extends Person {
    private String regNo;
    private String paycode;
    private String course;

    public Student(String name, String regNo, String paycode, String course) {
        super(name, ""); // Email can be set later or left empty
        this.regNo = regNo;
        this.paycode = paycode;
        this.course = course;
    }

    // Getters and setters
    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getPaycode() {
        return paycode;
    }

    public void setPaycode(String paycode) {
        this.paycode = paycode;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    @Override
    public String getRole() {
        return "Student";
    }
}
