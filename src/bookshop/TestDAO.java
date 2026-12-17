package bookshop;

import bookshop.dao.BookDAO;
import bookshop.dao.CategoryDAO;
import bookshop.model.Book;
import bookshop.model.Category;

import java.sql.SQLException;
import java.util.List;

public class TestDAO {

    public static void main(String[] args) {
        try {
            CategoryDAO categoryDAO = new CategoryDAO();
            BookDAO bookDAO = new BookDAO();

            System.out.println("--- All Categories (from sample data) ---");
            List<Category> categories = categoryDAO.getAllCategories();
            for (Category c : categories) {
                System.out.println(c);
            }

            System.out.println("\n--- Adding a NEW category ---");
            Category newCategory = new Category("Self-Help");
            categoryDAO.addCategory(newCategory);
            System.out.println("Category added. Refetching all categories:");
            for (Category c : categoryDAO.getAllCategories()) {
                System.out.println(c);
            }

            System.out.println("\n--- All Books (from sample data) ---");
            List<Book> books = bookDAO.getAllBooks();
            for (Book b : books) {
                System.out.println(b);
            }

            System.out.println("\n--- Checking ISBN lookup (duplicate check) ---");
            Book existing = bookDAO.getBookByIsbn("978-0001");
            if (existing != null) {
                System.out.println("Found existing book: " + existing.getTitle());
            } else {
                System.out.println("No book found with that ISBN.");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}