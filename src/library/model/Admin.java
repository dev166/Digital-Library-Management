package library.model;

import library.interfaces.Manageable;

public class Admin extends Person implements Manageable {
    private int adminId;
    private String username;
    private String password;

    public Admin() {
    }

    public Admin(int adminId, String fullName, String username, String password) {
        super(fullName);
        this.adminId = adminId;
        this.username = username;
        this.password = password;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String addBook() {
        return "Book added by admin: " + getFullName();
    }

    public String updateBook() {
        return "Book updated by admin: " + getFullName();
    }

    public String deleteBook() {
        return "Book deleted by admin: " + getFullName();
    }

    @Override
    public void add() {
    }

    @Override
    public void update() {
    }

    @Override
    public void delete() {
    }

    @Override
    public String displayInfo() {
        return "Admin ID: " + adminId + ", " + super.displayInfo() + ", Username: " + username;
    }
}
