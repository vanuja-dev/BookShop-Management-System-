package bookshop;

import bookshop.model.Book;
import bookshop.service.BookService;
import bookshop.service.CategoryService;

import java.sql.SQLException;

public class TestService {

    public static void main(String[] args) {
        CategoryService categoryService = new CategoryService();
        BookService bookService = new BookService();

        System.out.println("--- Test 1: Reject empty category name ---");
        try {
            categoryService.addCategory("   ");
            System.out.println("ERROR: This should have been rejected!");
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly rejected: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        System.out.println("\n--- Test 2: Reject duplicate category ---");
        try {
            categoryService.addCategory("Fiction"); // already exists from Phase 3 sample data
            System.out.println("ERROR: This should have been rejected!");
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly rejected: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        System.out.println("\n--- Test 3: Reject duplicate ISBN ---");
        try {
            Book duplicateBook = new Book("978-0001", "Fake Duplicate", "Someone", 1, 1, 999.00, 5);
            bookService.addBook(duplicateBook); // 978-0001 already exists
            System.out.println("ERROR: This should have been rejected!");
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly rejected: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        System.out.println("\n--- Test 4: Valid new book should succeed ---");
        try {
            Book validBook = new Book("978-0099", "OOP Concepts Made Easy", "A. Fernando", 2, 1, 2200.00, 12);
            bookService.addBook(validBook);
            System.out.println("Book added successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Unexpected rejection: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}