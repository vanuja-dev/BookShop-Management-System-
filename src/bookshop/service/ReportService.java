package bookshop.service;

import bookshop.dao.BookDAO;
import bookshop.dao.CategoryDAO;
import bookshop.dao.CustomerDAO;
import bookshop.dao.SaleDAO;
import bookshop.dao.SupplierDAO;
import bookshop.model.Book;
import bookshop.model.Category;
import bookshop.model.Customer;
import bookshop.model.Supplier;
import bookshop.util.PdfInvoice;
import bookshop.util.PdfTableReport;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads the real data from the database and turns it into PDF reports
 * and sales bills. The actual PDF drawing is done by the classes in the util package.
 */
public class ReportService {

    // Same rule as the Stock screen: fewer than 5 copies = LOW STOCK
    private static final int LOW_STOCK_THRESHOLD = 5;

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_ONLY =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private SaleDAO saleDAO = new SaleDAO();
    private BookDAO bookDAO = new BookDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private SupplierDAO supplierDAO = new SupplierDAO();
    private CustomerDAO customerDAO = new CustomerDAO();

    /** Sale number 12 becomes the invoice number INV-000012. */
    public static String invoiceNumber(int saleId) {
        return String.format("INV-%06d", saleId);
    }

    // ----- Sales bill (invoice) -----

    public void createInvoice(int saleId, File file) throws SQLException, IOException {
        Object[] header = saleDAO.getSaleHeader(saleId);
        if (header == null) {
            throw new IllegalArgumentException("Sale #" + saleId + " was not found in the database.");
        }
        List<Object[]> items = saleDAO.getInvoiceItems(saleId);

        PdfInvoice.Data data = new PdfInvoice.Data();
        data.invoiceNo = invoiceNumber(saleId);
        data.dateText = formatDateTime(header[1]);
        data.customerName = text(header[2]);
        data.customerPhone = text(header[3]);
        data.customerEmail = text(header[4]);
        data.customerAddress = text(header[5]);
        data.servedBy = text(header[6]);
        data.total = ((Number) header[7]).doubleValue();

        for (Object[] row : items) {
            data.lines.add(new PdfInvoice.Line(
                    text(row[0]), text(row[1]),
                    ((Number) row[2]).intValue(), ((Number) row[3]).doubleValue()));
        }

        PdfInvoice.create(file, data);
    }

    // ----- Sales report (all sales, or only a date range) -----

    /** from / to can be null. Returns how many sales were included. */
    public int createSalesReport(File file, LocalDate from, LocalDate to, String generatedBy)
            throws SQLException, IOException {

        List<String[]> rows = new ArrayList<>();
        double revenue = 0;

        for (Object[] sale : saleDAO.getAllSalesSummary()) {
            Timestamp when = (Timestamp) sale[1];
            LocalDate day = when.toLocalDateTime().toLocalDate();
            if (from != null && day.isBefore(from)) {
                continue;
            }
            if (to != null && day.isAfter(to)) {
                continue;
            }
            double total = ((Number) sale[4]).doubleValue();
            revenue += total;
            rows.add(new String[]{
                    invoiceNumber(((Number) sale[0]).intValue()),
                    formatDateTime(when),
                    text(sale[2]),
                    text(sale[3]),
                    money(total)
            });
        }

        String period;
        if (from == null && to == null) {
            period = "Period: All dates";
        } else {
            period = "Period: " + (from == null ? "Beginning" : from.format(DATE_ONLY))
                    + "  to  " + (to == null ? "Today" : to.format(DATE_ONLY));
        }

        PdfTableReport.create(file, "Sales Report",
                subtitle(period, generatedBy), false,
                new String[]{"Invoice No", "Date & Time", "Customer", "Sold By", "Total (Rs.)"},
                new double[]{16, 24, 24, 20, 16},
                new char[]{'L', 'L', 'L', 'L', 'R'},
                rows,
                new String[]{"Number of sales: " + rows.size(), "Total revenue: Rs. " + money(revenue)});
        return rows.size();
    }

    // ----- Stock report -----

    public void createStockReport(File file, String generatedBy) throws SQLException, IOException {
        List<Book> books = bookDAO.getAllBooks();

        List<String[]> rows = new ArrayList<>();
        int totalUnits = 0;
        int lowStockCount = 0;
        double totalValue = 0;

        for (Book b : books) {
            boolean low = b.getStockQuantity() < LOW_STOCK_THRESHOLD;
            double value = b.getPrice() * b.getStockQuantity();
            totalUnits += b.getStockQuantity();
            totalValue += value;
            if (low) {
                lowStockCount++;
            }
            rows.add(new String[]{
                    String.valueOf(b.getBookId()), b.getTitle(), b.getAuthor(),
                    String.valueOf(b.getStockQuantity()), money(b.getPrice()), money(value),
                    low ? "LOW STOCK" : "OK"
            });
        }

        PdfTableReport.create(file, "Stock Report",
                subtitle("Low stock = fewer than " + LOW_STOCK_THRESHOLD + " copies", generatedBy), true,
                new String[]{"ID", "Title", "Author", "In Stock", "Price (Rs.)", "Stock Value (Rs.)", "Status"},
                new double[]{6, 30, 22, 9, 12, 16, 11},
                new char[]{'C', 'L', 'L', 'C', 'R', 'R', 'C'},
                rows,
                new String[]{"Book titles: " + books.size() + "     Total copies: " + totalUnits
                                + "     Low-stock titles: " + lowStockCount,
                        "Total stock value: Rs. " + money(totalValue)});
    }

    // ----- Book catalogue -----

    public void createBookCatalogueReport(File file, String generatedBy) throws SQLException, IOException {
        Map<Integer, String> categoryNames = new HashMap<>();
        for (Category c : categoryDAO.getAllCategories()) {
            categoryNames.put(c.getCategoryId(), c.getCategoryName());
        }
        Map<Integer, String> supplierNames = new HashMap<>();
        for (Supplier s : supplierDAO.getAllSuppliers()) {
            supplierNames.put(s.getSupplierId(), s.getSupplierName());
        }

        List<Book> books = bookDAO.getAllBooks();
        List<String[]> rows = new ArrayList<>();
        for (Book b : books) {
            rows.add(new String[]{
                    String.valueOf(b.getBookId()), b.getIsbn(), b.getTitle(), b.getAuthor(),
                    categoryNames.getOrDefault(b.getCategoryId(), "-"),
                    supplierNames.getOrDefault(b.getSupplierId(), "-"),
                    money(b.getPrice()), String.valueOf(b.getStockQuantity())
            });
        }

        PdfTableReport.create(file, "Book Catalogue",
                subtitle("All books in the shop", generatedBy), true,
                new String[]{"ID", "ISBN", "Title", "Author", "Category", "Supplier", "Price (Rs.)", "Stock"},
                new double[]{5, 11, 25, 17, 11, 15, 10, 6},
                new char[]{'C', 'L', 'L', 'L', 'L', 'L', 'R', 'C'},
                rows,
                new String[]{"Total book titles: " + books.size()});
    }

    // ----- Customer list -----

    public void createCustomerReport(File file, String generatedBy) throws SQLException, IOException {
        List<Customer> customers = customerDAO.getAllCustomers();
        List<String[]> rows = new ArrayList<>();
        for (Customer c : customers) {
            rows.add(new String[]{
                    String.valueOf(c.getCustomerId()), c.getCustomerName(),
                    text(c.getContactNumber()), text(c.getEmail()), text(c.getAddress())
            });
        }

        PdfTableReport.create(file, "Customer List",
                subtitle("All registered customers", generatedBy), false,
                new String[]{"ID", "Name", "Contact", "Email", "Address"},
                new double[]{6, 24, 17, 25, 28},
                new char[]{'C', 'L', 'L', 'L', 'L'},
                rows,
                new String[]{"Total customers: " + customers.size()});
    }

    // ----- Supplier list -----

    public void createSupplierReport(File file, String generatedBy) throws SQLException, IOException {
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        List<String[]> rows = new ArrayList<>();
        for (Supplier s : suppliers) {
            rows.add(new String[]{
                    String.valueOf(s.getSupplierId()), s.getSupplierName(),
                    text(s.getContactNumber()), text(s.getEmail()), text(s.getAddress())
            });
        }

        PdfTableReport.create(file, "Supplier List",
                subtitle("All book suppliers", generatedBy), false,
                new String[]{"ID", "Supplier", "Contact", "Email", "Address"},
                new double[]{6, 26, 16, 26, 26},
                new char[]{'C', 'L', 'L', 'L', 'L'},
                rows,
                new String[]{"Total suppliers: " + suppliers.size()});
    }

    // ----- Small helpers -----

    private String[] subtitle(String firstLine, String generatedBy) {
        return new String[]{
                firstLine,
                "Generated on " + LocalDateTime.now().format(DATE_TIME) + "   |   Generated by: " + generatedBy
        };
    }

    private String formatDateTime(Object value) {
        if (value instanceof Timestamp) {
            return ((Timestamp) value).toLocalDateTime().format(DATE_TIME);
        }
        return text(value);
    }

    private String text(Object value) {
        return value == null ? "" : value.toString();
    }

    private String money(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}