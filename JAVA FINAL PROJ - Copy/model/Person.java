package model;

public abstract class Person {
    private String name;
    private String email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    // Getters and setters (Encapsulation)
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    // Polymorphic method (to be overridden)
    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + ": " + name + " (" + email + ")";
    }
}
