package bookshop.dao;

import bookshop.model.Book;
import bookshop.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // CREATE
    public void addBook(Book book) throws SQLException {
        String sql = "INSERT INTO Books (ISBN, Title, Author, CategoryID, SupplierID, Price, StockQuantity) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setInt(4, book.getCategoryId());
            stmt.setInt(5, book.getSupplierId());
            stmt.setDouble(6, book.getPrice());
            stmt.setInt(7, book.getStockQuantity());
            stmt.executeUpdate();
        }
    }

    // READ ALL
    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Books";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                books.add(mapRowToBook(rs));
            }
        }
        return books;
    }

    // READ BY ID
    public Book getBookById(int bookId) throws SQLException {
        String sql = "SELECT * FROM Books WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBook(rs);
                }
            }
        }
        return null;
    }

    // READ BY ISBN - useful for checking duplicates before adding a new book
    public Book getBookByIsbn(String isbn) throws SQLException {
        String sql = "SELECT * FROM Books WHERE ISBN = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBook(rs);
                }
            }
        }
        return null; // no book found with this ISBN - means it's safe to add
    }

    // UPDATE
    public void updateBook(Book book) throws SQLException {
        String sql = "UPDATE Books SET ISBN = ?, Title = ?, Author = ?, CategoryID = ?, " +
                     "SupplierID = ?, Price = ?, StockQuantity = ? WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setInt(4, book.getCategoryId());
            stmt.setInt(5, book.getSupplierId());
            stmt.setDouble(6, book.getPrice());
            stmt.setInt(7, book.getStockQuantity());
            stmt.setInt(8, book.getBookId());
            stmt.executeUpdate();
        }
    }

    // DELETE
    public void deleteBook(int bookId) throws SQLException {
        String sql = "DELETE FROM Books WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            stmt.executeUpdate();
        }
    }

    private Book mapRowToBook(ResultSet rs) throws SQLException {
        return new Book(
                rs.getInt("BookID"),
                rs.getString("ISBN"),
                rs.getString("Title"),
                rs.getString("Author"),
                rs.getInt("CategoryID"),
                rs.getInt("SupplierID"),
                rs.getDouble("Price"),
                rs.getInt("StockQuantity")
        );
    }
}