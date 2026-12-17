package bookshop.service;

import bookshop.dao.BookDAO;
import bookshop.dao.SaleDAO;
import bookshop.model.Book;
import bookshop.model.Sale;
import bookshop.model.SaleItem;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SaleService {

    private SaleDAO saleDAO = new SaleDAO();
    private BookDAO bookDAO = new BookDAO();

    /**
     * cartItems: a list of [bookId, quantity] pairs the customer wants to buy.
     * Returns the generated Sale ID if successful.
     */
    public int processSale(int customerId, int userId, List<int[]> cartItems) throws SQLException {

        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cannot process a sale with no items.");
        }

        List<SaleItem> saleItems = new ArrayList<>();
        double total = 0;

        // Friendly, early validation - gives a clear message before even
        // touching the database. The DAO's SQL-level check (Step 15.2) is
        // the final, guaranteed safety net in case stock changed since this check.
        for (int[] entry : cartItems) {
            int bookId = entry[0];
            int quantity = entry[1];

            Book book = bookDAO.getBookById(bookId);
            if (book == null) {
                throw new IllegalArgumentException("Book ID " + bookId + " does not exist.");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero for " + book.getTitle());
            }
            if (quantity > book.getStockQuantity()) {
                throw new IllegalArgumentException(
                        "Not enough stock for '" + book.getTitle() + "'. Available: "
                                + book.getStockQuantity() + ", Requested: " + quantity);
            }

            SaleItem item = new SaleItem(0, bookId, quantity, book.getPrice());
            saleItems.add(item);
            total += item.getSubtotal();
        }

        Sale sale = new Sale(customerId, userId, total);

        // SaleDAO handles the actual transaction (Sale + SaleItems + stock reduction)
        return saleDAO.recordSale(sale, saleItems);
    }
}