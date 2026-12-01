package model.bean;

public class User {
    private int id;
    private String username, password, lastname, firstname, email, phone, role;
    private boolean active;
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isStaff() { return isAdmin() || "STAFF".equals(role); }
    public String getFullname() { return (lastname + " " + firstname).trim(); }
    public String getRoleName() { return isAdmin() ? "Quản trị viên" : isStaff() ? "Nhân viên" : "Người đăng ký"; }

    public int getId() { return id; }
    public void setId(int value) { id=value; }
    public String getUsername() { return username; }
    public void setUsername(String value) { username=value; }
    public String getPassword() { return password; }
    public void setPassword(String value) { password=value; }
    public String getLastname() { return lastname; }
    public void setLastname(String value) { lastname=value; }
    public String getFirstname() { return firstname; }
    public void setFirstname(String value) { firstname=value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email=value; }
    public String getPhone() { return phone; }
    public void setPhone(String value) { phone=value; }
    public String getRole() { return role; }
    public void setRole(String value) { role=value; }
    public boolean getActive() { return active; }
    public void setActive(boolean value) { active=value; }
}
