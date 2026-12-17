package bookshop.dao;

import bookshop.model.Admin;
import bookshop.model.Staff;
import bookshop.model.User;
import bookshop.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM Users WHERE Username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("UserID");
                    String dbUsername = rs.getString("Username");
                    String password = rs.getString("Password");
                    String fullName = rs.getString("FullName");
                    String role = rs.getString("Role");

                    if ("Admin".equals(role)) {
                        return new Admin(userId, dbUsername, password, fullName);
                    } else {
                        return new Staff(userId, dbUsername, password, fullName);
                    }
                }
            }
        }
        return null;
    }

    // NEW: registers a new Admin or Staff account
    public void addUser(User user) throws SQLException {
        String sql = "INSERT INTO Users (Username, Password, Role, FullName) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole()); // polymorphic call - "Admin" or "Staff"
            stmt.setString(4, user.getFullName());
            stmt.executeUpdate();
        }
    }
}