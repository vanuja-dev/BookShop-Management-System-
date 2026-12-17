package bookshop.service;

import bookshop.dao.CategoryDAO;
import bookshop.model.Category;

import java.sql.SQLException;
import java.util.List;

public class CategoryService {

    private CategoryDAO categoryDAO = new CategoryDAO();

    public void addCategory(String categoryName) throws SQLException {
        // Rule 1: name cannot be empty
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }

        // Rule 2: name cannot already exist (case-insensitive check)
        for (Category existing : categoryDAO.getAllCategories()) {
            if (existing.getCategoryName().equalsIgnoreCase(categoryName.trim())) {
                throw new IllegalArgumentException("Category '" + categoryName + "' already exists.");
            }
        }

        Category category = new Category(categoryName.trim());
        categoryDAO.addCategory(category);
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.getAllCategories();
    }

    public void updateCategory(int categoryId, String newName) throws SQLException {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }

        Category category = categoryDAO.getCategoryById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category ID " + categoryId + " does not exist.");
        }

        category.setCategoryName(newName.trim());
        categoryDAO.updateCategory(category);
    }

    public void deleteCategory(int categoryId) throws SQLException {
        Category category = categoryDAO.getCategoryById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category ID " + categoryId + " does not exist.");
        }
        categoryDAO.deleteCategory(categoryId);
    }
}