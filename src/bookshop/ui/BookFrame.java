package bookshop.ui;

import bookshop.model.Book;
import bookshop.service.BookService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class BookFrame extends JFrame {

    private BookService bookService = new BookService();
    private DefaultTableModel tableModel;
    private JTable table;

    private JTextField isbnField, titleField, authorField, categoryIdField, supplierIdField, priceField, stockField, idField;
    private JButton updateButton;
    private JButton deleteButton;

    public BookFrame() {
        setTitle("Book Management");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        BackgroundPanel background = new BackgroundPanel(new Color(232, 240, 254), Color.WHITE);
        setContentPane(background);

        JPanel formPanel = new JPanel(new GridLayout(2, 7, 5, 5));
        formPanel.setOpaque(false);
        isbnField = new JTextField();
        titleField = new JTextField();
        authorField = new JTextField();
        categoryIdField = new JTextField();
        supplierIdField = new JTextField();
        priceField = new JTextField();
        stockField = new JTextField();

        formPanel.add(new JLabel("ISBN"));
        formPanel.add(new JLabel("Title"));
        formPanel.add(new JLabel("Author"));
        formPanel.add(new JLabel("Category ID"));
        formPanel.add(new JLabel("Supplier ID"));
        formPanel.add(new JLabel("Price"));
        formPanel.add(new JLabel("Stock"));

        formPanel.add(isbnField);
        formPanel.add(titleField);
        formPanel.add(authorField);
        formPanel.add(categoryIdField);
        formPanel.add(supplierIdField);
        formPanel.add(priceField);
        formPanel.add(stockField);

        JButton addButton = new JButton("Add Book");
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(addButton, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "ISBN", "Title", "Author", "CategoryID", "SupplierID", "Price", "Stock"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        idField = new JTextField(4);
        idField.setEditable(false);
        updateButton = new JButton("Update Selected Book");
        deleteButton = new JButton("Delete Selected Book");
        JButton refreshButton = new JButton("Refresh");
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        bottomPanel.add(new JLabel("Selected ID:"));
        bottomPanel.add(idField);
        bottomPanel.add(updateButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(refreshButton);

        background.add(topPanel, BorderLayout.NORTH);
        background.add(scrollPane, BorderLayout.CENTER);
        background.add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            try {
                Book book = new Book(
                        isbnField.getText(), titleField.getText(), authorField.getText(),
                        Integer.parseInt(categoryIdField.getText()),
                        Integer.parseInt(supplierIdField.getText()),
                        Double.parseDouble(priceField.getText()),
                        Integer.parseInt(stockField.getText())
                );
                bookService.addBook(book);
                JOptionPane.showMessageDialog(this, "Book added successfully!");
                clearSelection();
                loadBooks();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Category ID, Supplier ID, Price, and Stock must be numbers.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        stockField.addActionListener(e -> addButton.doClick());

        updateButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                Book book = new Book(
                        id, isbnField.getText(), titleField.getText(), authorField.getText(),
                        Integer.parseInt(categoryIdField.getText()),
                        Integer.parseInt(supplierIdField.getText()),
                        Double.parseDouble(priceField.getText()),
                        Integer.parseInt(stockField.getText())
                );
                bookService.updateBook(book);
                JOptionPane.showMessageDialog(this, "Book updated successfully!");
                clearSelection();
                loadBooks();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Category ID, Supplier ID, Price, and Stock must be numbers.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                bookService.deleteBook(id);
                JOptionPane.showMessageDialog(this, "Book deleted successfully!");
                clearSelection();
                loadBooks();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        refreshButton.addActionListener(e -> loadBooks());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                idField.setText(tableModel.getValueAt(row, 0).toString());
                isbnField.setText(tableModel.getValueAt(row, 1).toString());
                titleField.setText(tableModel.getValueAt(row, 2).toString());
                authorField.setText(tableModel.getValueAt(row, 3).toString());
                categoryIdField.setText(tableModel.getValueAt(row, 4).toString());
                supplierIdField.setText(tableModel.getValueAt(row, 5).toString());
                priceField.setText(tableModel.getValueAt(row, 6).toString());
                stockField.setText(tableModel.getValueAt(row, 7).toString());
                updateButton.setEnabled(true);
                deleteButton.setEnabled(true);
            }
        });

        loadBooks();
    }

    private void clearSelection() {
        isbnField.setText("");
        titleField.setText("");
        authorField.setText("");
        categoryIdField.setText("");
        supplierIdField.setText("");
        priceField.setText("");
        stockField.setText("");
        idField.setText("");
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        table.clearSelection();
    }

    private void loadBooks() {
        try {
            tableModel.setRowCount(0);
            List<Book> books = bookService.getAllBooks();
            for (Book b : books) {
                tableModel.addRow(new Object[]{
                        b.getBookId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                        b.getCategoryId(), b.getSupplierId(), b.getPrice(), b.getStockQuantity()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}