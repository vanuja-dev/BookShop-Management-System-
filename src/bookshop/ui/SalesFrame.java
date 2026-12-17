package bookshop.ui;

import bookshop.model.Book;
import bookshop.model.Customer;
import bookshop.model.User;
import bookshop.service.BookService;
import bookshop.service.CustomerService;
import bookshop.service.ReportService;
import bookshop.service.SaleService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalesFrame extends JFrame {

    private User loggedInUser;
    private CustomerService customerService = new CustomerService();
    private BookService bookService = new BookService();
    private SaleService saleService = new SaleService();
    private ReportService reportService = new ReportService();

    private JComboBox<String> customerCombo;
    private JTextField bookIdField;
    private JTextField quantityField;
    private DefaultTableModel cartTableModel;
    private JTable cartTable;
    private JLabel totalLabel;
    private JButton lastBillButton;

    private List<int[]> cartItems = new ArrayList<>();
    private double runningTotal = 0;
    private int lastSaleId = -1; // the most recent sale made in this window

    public SalesFrame(User loggedInUser) {
        this.loggedInUser = loggedInUser;

        setTitle("New Sale");
        setSize(900, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        BackgroundPanel background = new BackgroundPanel();
        setContentPane(background);

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setOpaque(false);

        JPanel customerPanel = new JPanel();
        customerPanel.setOpaque(false);
        customerCombo = new JComboBox<>();
        JButton newCustomerButton = new JButton("+ New Customer");
        customerPanel.add(new JLabel("Customer:"));
        customerPanel.add(customerCombo);
        customerPanel.add(newCustomerButton);

        JPanel addPanel = new JPanel();
        addPanel.setOpaque(false);
        bookIdField = new JTextField(4);
        quantityField = new JTextField(4);
        JButton addToCartButton = new JButton("Add to Cart");
        addPanel.add(new JLabel("Book ID:"));
        addPanel.add(bookIdField);
        addPanel.add(new JLabel("Quantity:"));
        addPanel.add(quantityField);
        addPanel.add(addToCartButton);

        topPanel.add(customerPanel);
        topPanel.add(addPanel);

        cartTableModel = new DefaultTableModel(new Object[]{"Book ID", "Title", "Qty", "Unit Price", "Subtotal"}, 0);
        cartTable = new JTable(cartTableModel);
        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        totalLabel = new JLabel("Total: Rs. 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel actionPanel = new JPanel();
        actionPanel.setOpaque(false);
        JButton removeButton = new JButton("Remove Selected Line");
        JButton historyButton = new JButton("View Sales History");
        lastBillButton = new JButton("Last Bill (PDF)");
        lastBillButton.setEnabled(false); // becomes available after a sale is completed
        JButton completeSaleButton = new JButton("Complete Sale");
        actionPanel.add(removeButton);
        actionPanel.add(historyButton);
        actionPanel.add(lastBillButton);
        actionPanel.add(completeSaleButton);

        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(actionPanel, BorderLayout.EAST);

        background.add(topPanel, BorderLayout.NORTH);
        background.add(scrollPane, BorderLayout.CENTER);
        background.add(bottomPanel, BorderLayout.SOUTH);

        loadCustomers();

        addToCartButton.addActionListener(e -> addToCart());
        quantityField.addActionListener(e -> addToCartButton.doClick());
        removeButton.addActionListener(e -> removeSelectedLine());
        completeSaleButton.addActionListener(e -> completeSale());
        historyButton.addActionListener(e -> new SalesHistoryFrame().setVisible(true));
        lastBillButton.addActionListener(e -> createBill(lastSaleId));

        newCustomerButton.addActionListener(e -> {
            CustomerFrame customerFrame = new CustomerFrame();
            customerFrame.setVisible(true);
        });

        this.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                loadCustomers();
            }
        });
    }

    private void loadCustomers() {
        try {
            String previouslySelected = (String) customerCombo.getSelectedItem();
            List<Customer> customers = customerService.getAllCustomers();
            customerCombo.removeAllItems();
            for (Customer c : customers) {
                customerCombo.addItem(c.getCustomerId() + " - " + c.getCustomerName());
            }
            if (previouslySelected != null) {
                customerCombo.setSelectedItem(previouslySelected);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addToCart() {
        try {
            int bookId = Integer.parseInt(bookIdField.getText());
            int quantity = Integer.parseInt(quantityField.getText());

            Book book = bookService.getBookById(bookId);
            if (book == null) {
                JOptionPane.showMessageDialog(this, "Book ID " + bookId + " does not exist.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (quantity > book.getStockQuantity()) {
                JOptionPane.showMessageDialog(this,
                        "Not enough stock. Available: " + book.getStockQuantity(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double subtotal = quantity * book.getPrice();

            cartItems.add(new int[]{bookId, quantity});
            cartTableModel.addRow(new Object[]{bookId, book.getTitle(), quantity, book.getPrice(), subtotal});

            runningTotal += subtotal;
            updateTotalLabel();

            bookIdField.setText("");
            quantityField.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Book ID and Quantity must be numbers.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeSelectedLine() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a line to remove.");
            return;
        }

        double subtotal = (double) cartTableModel.getValueAt(row, 4);
        runningTotal -= subtotal;
        updateTotalLabel();

        cartItems.remove(row);
        cartTableModel.removeRow(row);
    }

    private void updateTotalLabel() {
        totalLabel.setText(String.format("Total: Rs. %.2f", runningTotal));
    }

    private void completeSale() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty. Add at least one book before completing the sale.");
            return;
        }
        if (customerCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer.");
            return;
        }

        String selected = (String) customerCombo.getSelectedItem();
        int customerId = Integer.parseInt(selected.split(" - ")[0]);

        try {
            int saleId = saleService.processSale(customerId, loggedInUser.getUserId(), cartItems);
            String totalText = totalLabel.getText();

            lastSaleId = saleId;
            lastBillButton.setEnabled(true);

            cartItems.clear();
            cartTableModel.setRowCount(0);
            runningTotal = 0;
            updateTotalLabel();

            // Offer the bill straight away
            Object[] options = {"Create Bill (PDF)", "Not now"};
            int choice = JOptionPane.showOptionDialog(this,
                    "Sale #" + saleId + " completed successfully!\n" + totalText
                            + "\n\nDo you want to create the sales bill as a PDF?",
                    "Sale Completed", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                    null, options, options[0]);
            if (choice == 0) {
                createBill(saleId);
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Sale Failed", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Creates the PDF bill for a sale, using the data stored in the database. */
    private void createBill(int saleId) {
        if (saleId < 0) {
            return;
        }
        PdfActions.saveWithDialog(this,
                "Invoice_" + ReportService.invoiceNumber(saleId) + ".pdf",
                file -> reportService.createInvoice(saleId, file));
    }
}