package model;

public class Account extends RootModel {
    private User user;
    private String username;
    private String email;
    private String passwordHash;
    private String role = "MEMBER";

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) {
        this.role = role == null ? "MEMBER" : role.toUpperCase();
    }
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean canModerate() {
        return isAdmin() || "MODERATOR".equals(role);
    }
}
