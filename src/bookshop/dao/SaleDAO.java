package bookshop.dao;

import bookshop.model.Sale;
import bookshop.model.SaleItem;
import bookshop.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    private static final String INSERT_SALE_SQL =
            "INSERT INTO Sales (CustomerID, UserID, TotalAmount) VALUES (?, ?, ?)";

    private static final String INSERT_ITEM_SQL =
            "INSERT INTO SaleItems (SaleID, BookID, Quantity, UnitPrice) VALUES (?, ?, ?, ?)";

    private static final String REDUCE_STOCK_SQL =
            "UPDATE Books SET StockQuantity = StockQuantity - ? WHERE BookID = ? AND StockQuantity >= ?";

    public int recordSale(Sale sale, List<SaleItem> items) throws SQLException {
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int saleId = insertSale(conn, sale);
            insertSaleItems(conn, saleId, items);
            reduceStockForItems(conn, items);

            conn.commit();
            return saleId;

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    private int insertSale(Connection conn, Sale sale) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(INSERT_SALE_SQL, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, sale.getCustomerId());
            stmt.setInt(2, sale.getUserId());
            stmt.setDouble(3, sale.getTotalAmount());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Failed to retrieve generated Sale ID.");
            }
        }
    }

    private void insertSaleItems(Connection conn, int saleId, List<SaleItem> items) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(INSERT_ITEM_SQL)) {
            for (SaleItem item : items) {
                stmt.setInt(1, saleId);
                stmt.setInt(2, item.getBookId());
                stmt.setInt(3, item.getQuantity());
                stmt.setDouble(4, item.getUnitPrice());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void reduceStockForItems(Connection conn, List<SaleItem> items) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(REDUCE_STOCK_SQL)) {
            for (SaleItem item : items) {
                stmt.setInt(1, item.getQuantity());
                stmt.setInt(2, item.getBookId());
                stmt.setInt(3, item.getQuantity());

                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected == 0) {
                    throw new SQLException("Insufficient stock for Book ID " + item.getBookId()
                            + ". The sale has been cancelled.");
                }
            }
        }
    }

    // ----- Sales reporting -----

    /**
     * Returns a summary row for every sale: SaleID, Date, Customer name,
     * Staff/Admin name who processed it, and the Total.
     */
    public List<Object[]> getAllSalesSummary() throws SQLException {
        String sql = "SELECT s.SaleID, s.SaleDate, c.CustomerName, u.FullName AS StaffName, s.TotalAmount " +
                     "FROM Sales s " +
                     "JOIN Customers c ON s.CustomerID = c.CustomerID " +
                     "JOIN Users u ON s.UserID = u.UserID " +
                     "ORDER BY s.SaleDate DESC";

        List<Object[]> rows = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getInt("SaleID"),
                        rs.getTimestamp("SaleDate"),
                        rs.getString("CustomerName"),
                        rs.getString("StaffName"),
                        rs.getDouble("TotalAmount")
                });
            }
        }
        return rows;
    }

    /**
     * Returns every book line item for one specific sale: title, quantity,
     * unit price and subtotal.
     */
    public List<Object[]> getSaleItemDetails(int saleId) throws SQLException {
        String sql = "SELECT b.Title, si.Quantity, si.UnitPrice " +
                     "FROM SaleItems si " +
                     "JOIN Books b ON si.BookID = b.BookID " +
                     "WHERE si.SaleID = ?";

        List<Object[]> rows = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, saleId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String title = rs.getString("Title");
                    int quantity = rs.getInt("Quantity");
                    double unitPrice = rs.getDouble("UnitPrice");
                    double subtotal = quantity * unitPrice;

                    rows.add(new Object[]{title, quantity, unitPrice, subtotal});
                }
            }
        }
        return rows;
    }

    // ----- NEW: data for the printed sales bill (invoice) -----

    /**
     * The top part of a bill. Returns one row:
     * {SaleID, SaleDate, CustomerName, ContactNumber, Email, Address, StaffName, TotalAmount}
     * or null if there is no sale with this ID.
     */
    public Object[] getSaleHeader(int saleId) throws SQLException {
        String sql = "SELECT s.SaleID, s.SaleDate, c.CustomerName, c.ContactNumber, c.Email, c.Address, " +
                     "u.FullName AS StaffName, s.TotalAmount " +
                     "FROM Sales s " +
                     "JOIN Customers c ON s.CustomerID = c.CustomerID " +
                     "JOIN Users u ON s.UserID = u.UserID " +
                     "WHERE s.SaleID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, saleId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                            rs.getInt("SaleID"),
                            rs.getTimestamp("SaleDate"),
                            rs.getString("CustomerName"),
                            rs.getString("ContactNumber"),
                            rs.getString("Email"),
                            rs.getString("Address"),
                            rs.getString("StaffName"),
                            rs.getDouble("TotalAmount")
                    };
                }
            }
        }
        return null;
    }

    /**
     * The book lines of a bill. Each row: {Title, ISBN, Quantity, UnitPrice}
     */
    public List<Object[]> getInvoiceItems(int saleId) throws SQLException {
        String sql = "SELECT b.Title, b.ISBN, si.Quantity, si.UnitPrice " +
                     "FROM SaleItems si " +
                     "JOIN Books b ON si.BookID = b.BookID " +
                     "WHERE si.SaleID = ? " +
                     "ORDER BY si.SaleItemID";

        List<Object[]> rows = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, saleId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("Title"),
                            rs.getString("ISBN"),
                            rs.getInt("Quantity"),
                            rs.getDouble("UnitPrice")
                    });
                }
            }
        }
        return rows;
    }
}