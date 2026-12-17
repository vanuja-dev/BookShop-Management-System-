package bookshop.model;

public class Staff extends User {

    public Staff(String username, String password, String fullName) {
        super(username, password, fullName);
    }

    public Staff(int userId, String username, String password, String fullName) {
        super(userId, username, password, fullName);
    }

    @Override
    public String getRole() {
        return "Staff";
    }

    @Override
    public boolean canManageBooks() {
        return false; // Staff can only VIEW books, not add/update/delete
    }
}