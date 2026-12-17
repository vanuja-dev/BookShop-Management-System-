package bookshop.ui;

import bookshop.model.Book;
import bookshop.service.BookService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StockFrame extends JFrame {

    private BookService bookService = new BookService();
    private DefaultTableModel tableModel;
    private JTable table;

    private static final int LOW_STOCK_THRESHOLD = 5;

    public StockFrame() {
        setTitle("Stock Overview");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        BackgroundPanel background = new BackgroundPanel(new Color(232, 240, 254), Color.WHITE);
        setContentPane(background);

        tableModel = new DefaultTableModel(new Object[]{"Book ID", "Title", "Stock", "Status"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        JTextField idField = new JTextField(4);
        JTextField quantityField = new JTextField(4);
        JButton restockButton = new JButton("Restock (Add Quantity)");
        JButton refreshButton = new JButton("Refresh");

        bottomPanel.add(new JLabel("Book ID:"));
        bottomPanel.add(idField);
        bottomPanel.add(new JLabel("Add Qty:"));
        bottomPanel.add(quantityField);
        bottomPanel.add(restockButton);
        bottomPanel.add(refreshButton);

        background.add(scrollPane, BorderLayout.CENTER);
        background.add(bottomPanel, BorderLayout.SOUTH);

        restockButton.addActionListener(e -> {
            try {
                int bookId = Integer.parseInt(idField.getText());
                int quantity = Integer.parseInt(quantityField.getText());
                bookService.increaseStock(bookId, quantity);
                JOptionPane.showMessageDialog(this, "Stock updated successfully!");
                idField.setText("");
                quantityField.setText("");
                loadStock();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Book ID and Quantity must be numbers.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        refreshButton.addActionListener(e -> loadStock());

        loadStock();
    }

    private void loadStock() {
        try {
            tableModel.setRowCount(0);
            List<Book> books = bookService.getAllBooks();
            for (Book b : books) {
                String status = b.getStockQuantity() < LOW_STOCK_THRESHOLD ? "LOW STOCK" : "OK";
                tableModel.addRow(new Object[]{
                        b.getBookId(), b.getTitle(), b.getStockQuantity(), status
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}