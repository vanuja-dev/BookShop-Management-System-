package bookshop.dao;

import bookshop.model.Category;
import bookshop.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    // CREATE - add a new category
    public void addCategory(Category category) throws SQLException {
        String sql = "INSERT INTO Categories (CategoryName) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category.getCategoryName());
            stmt.executeUpdate();
        }
    }

    // READ - get all categories
    public List<Category> getAllCategories() throws SQLException {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT * FROM Categories";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Category category = new Category(
                        rs.getInt("CategoryID"),
                        rs.getString("CategoryName")
                );
                categories.add(category);
            }
        }
        return categories;
    }

    // READ - get one category by ID
    public Category getCategoryById(int categoryId) throws SQLException {
        String sql = "SELECT * FROM Categories WHERE CategoryID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Category(rs.getInt("CategoryID"), rs.getString("CategoryName"));
                }
            }
        }
        return null; // no category found with this ID
    }

    // UPDATE - modify an existing category
    public void updateCategory(Category category) throws SQLException {
        String sql = "UPDATE Categories SET CategoryName = ? WHERE CategoryID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category.getCategoryName());
            stmt.setInt(2, category.getCategoryId());
            stmt.executeUpdate();
        }
    }

    // DELETE - remove a category
    public void deleteCategory(int categoryId) throws SQLException {
        String sql = "DELETE FROM Categories WHERE CategoryID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);
            stmt.executeUpdate();
        }
    }
}