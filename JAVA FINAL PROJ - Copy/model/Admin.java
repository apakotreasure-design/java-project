package model;

public class Admin extends Person {
    private String adminId;
    private String username;

    public Admin(String name, String email, String adminId, String username) {
        super(name, email);
        this.adminId = adminId;
        this.username = username;
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}
