package bookshop.service;

import bookshop.dao.BookDAO;
import bookshop.model.Book;

import java.sql.SQLException;
import java.util.List;

public class BookService {

    private BookDAO bookDAO = new BookDAO();

    public void addBook(Book book) throws SQLException {
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty.");
        }
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }

        Book existing = bookDAO.getBookByIsbn(book.getIsbn());
        if (existing != null) {
            throw new IllegalArgumentException("A book with ISBN " + book.getIsbn() + " already exists.");
        }

        bookDAO.addBook(book);
    }

    public List<Book> getAllBooks() throws SQLException {
        return bookDAO.getAllBooks();
    }

    public Book getBookById(int bookId) throws SQLException {
        return bookDAO.getBookById(bookId);
    }

    public void updateBook(Book book) throws SQLException {
        Book existing = bookDAO.getBookById(book.getBookId());
        if (existing == null) {
            throw new IllegalArgumentException("Book ID " + book.getBookId() + " does not exist.");
        }
        bookDAO.updateBook(book);
    }

    public void deleteBook(int bookId) throws SQLException {
        Book existing = bookDAO.getBookById(bookId);
        if (existing == null) {
            throw new IllegalArgumentException("Book ID " + bookId + " does not exist.");
        }
        bookDAO.deleteBook(bookId);
    }

    public void increaseStock(int bookId, int quantityToAdd) throws SQLException {
        if (quantityToAdd <= 0) {
            throw new IllegalArgumentException("Quantity to add must be greater than zero.");
        }

        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book ID " + bookId + " does not exist.");
        }

        book.setStockQuantity(book.getStockQuantity() + quantityToAdd);
        bookDAO.updateBook(book);
    }

    public void decreaseStock(int bookId, int quantityToRemove) throws SQLException {
        if (quantityToRemove <= 0) {
            throw new IllegalArgumentException("Quantity to remove must be greater than zero.");
        }

        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book ID " + bookId + " does not exist.");
        }

        if (quantityToRemove > book.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Not enough stock for '" + book.getTitle() + "'. Available: "
                            + book.getStockQuantity() + ", Requested: " + quantityToRemove);
        }

        book.setStockQuantity(book.getStockQuantity() - quantityToRemove);
        bookDAO.updateBook(book);
    }
}