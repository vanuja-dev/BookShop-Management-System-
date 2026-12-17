package bookshop.service;

import bookshop.dao.UserDAO;
import bookshop.model.Admin;
import bookshop.model.Staff;
import bookshop.model.User;

import java.sql.SQLException;

public class AuthService {

    private UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }

        User user = userDAO.findByUsername(username.trim());

        if (user == null || !user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        return user;
    }

    // NEW: registers a new Admin or Staff account
    public void register(String username, String password, String fullName, String role) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }

        User existing = userDAO.findByUsername(username.trim());
        if (existing != null) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }

        User newUser;
        if ("Admin".equals(role)) {
            newUser = new Admin(username.trim(), password, fullName.trim());
        } else {
            newUser = new Staff(username.trim(), password, fullName.trim());
        }

        userDAO.addUser(newUser);
    }
}