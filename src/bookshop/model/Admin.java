package bookshop.model;

public class Admin extends User {

    public Admin(String username, String password, String fullName) {
        super(username, password, fullName);
    }

    public Admin(int userId, String username, String password, String fullName) {
        super(userId, username, password, fullName);
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public boolean canManageBooks() {
        return true; // Admin is allowed to add, update, and delete books
    }
}