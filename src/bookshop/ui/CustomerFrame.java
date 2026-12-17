package bookshop.ui;

import bookshop.model.Customer;
import bookshop.service.CustomerService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerFrame extends JFrame {

    private CustomerService customerService = new CustomerService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField nameField, contactField, emailField, addressField, idField;
    private JButton updateButton;
    private JButton deleteButton;

    public CustomerFrame() {
        setTitle("Customer Management");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        BackgroundPanel background = new BackgroundPanel(new Color(232, 240, 254), Color.WHITE);
        setContentPane(background);

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        formPanel.setOpaque(false);
        nameField = new JTextField();
        contactField = new JTextField();
        emailField = new JTextField();
        addressField = new JTextField();

        formPanel.add(new JLabel("Name"));
        formPanel.add(new JLabel("Contact Number"));
        formPanel.add(new JLabel("Email"));
        formPanel.add(new JLabel("Address"));
        formPanel.add(nameField);
        formPanel.add(contactField);
        formPanel.add(emailField);
        formPanel.add(addressField);

        JButton addButton = new JButton("Add Customer");
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(addButton, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Contact", "Email", "Address"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        idField = new JTextField(4);
        idField.setEditable(false);
        updateButton = new JButton("Update Selected Customer");
        deleteButton = new JButton("Delete Selected Customer");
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
                Customer customer = new Customer(nameField.getText(), contactField.getText(), emailField.getText(), addressField.getText());
                customerService.addCustomer(customer);
                JOptionPane.showMessageDialog(this, "Customer added successfully!");
                clearSelection();
                loadCustomers();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        addressField.addActionListener(e -> addButton.doClick());

        updateButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                Customer customer = new Customer(id, nameField.getText(), contactField.getText(), emailField.getText(), addressField.getText());
                customerService.updateCustomer(customer);
                JOptionPane.showMessageDialog(this, "Customer updated successfully!");
                clearSelection();
                loadCustomers();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                customerService.deleteCustomer(id);
                JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
                clearSelection();
                loadCustomers();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        refreshButton.addActionListener(e -> loadCustomers());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                contactField.setText(nullSafe(tableModel.getValueAt(row, 2)));
                emailField.setText(nullSafe(tableModel.getValueAt(row, 3)));
                addressField.setText(nullSafe(tableModel.getValueAt(row, 4)));
                updateButton.setEnabled(true);
                deleteButton.setEnabled(true);
            }
        });

        loadCustomers();
    }

    private String nullSafe(Object value) {
        return value == null ? "" : value.toString();
    }

    private void clearSelection() {
        nameField.setText("");
        contactField.setText("");
        emailField.setText("");
        addressField.setText("");
        idField.setText("");
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        table.clearSelection();
    }

    public void loadCustomers() {
        try {
            tableModel.setRowCount(0);
            List<Customer> customers = customerService.getAllCustomers();
            for (Customer c : customers) {
                tableModel.addRow(new Object[]{
                        c.getCustomerId(), c.getCustomerName(), c.getContactNumber(), c.getEmail(), c.getAddress()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}