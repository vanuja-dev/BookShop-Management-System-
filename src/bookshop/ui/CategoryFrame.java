package bookshop.ui;

import bookshop.model.Category;
import bookshop.service.CategoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CategoryFrame extends JFrame {

    private CategoryService categoryService = new CategoryService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField nameField;

    public CategoryFrame() {
        setTitle("Category Management");
        setSize(520, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        BackgroundPanel background = new BackgroundPanel(new Color(232, 240, 254), Color.WHITE);
        setContentPane(background);

        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        nameField = new JTextField(15);
        JButton addButton = new JButton("Add Category");
        topPanel.add(new JLabel("Category Name:"));
        topPanel.add(nameField);
        topPanel.add(addButton);

        // "Actions" column holds no real text - it's rendered as buttons instead
        tableModel = new DefaultTableModel(new Object[]{"ID", "Category Name", "Actions"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2; // only the Actions column responds to clicks
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(36);
        table.getColumnModel().getColumn(2).setCellRenderer(new ActionButtonRenderer());
        table.getColumnModel().getColumn(2).setCellEditor(new ActionButtonEditor(new ActionButtonEditor.ActionButtonListener() {
            @Override
            public void onEdit(int row) {
                editCategory(row);
            }

            @Override
            public void onDelete(int row) {
                deleteCategory(row);
            }
        }));

        JScrollPane scrollPane = new JScrollPane(table);

        JButton refreshButton = new JButton("Refresh");
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.add(refreshButton);

        background.add(topPanel, BorderLayout.NORTH);
        background.add(scrollPane, BorderLayout.CENTER);
        background.add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            try {
                categoryService.addCategory(nameField.getText());
                JOptionPane.showMessageDialog(this, "Category added successfully!");
                nameField.setText("");
                loadCategories();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        nameField.addActionListener(e -> addButton.doClick());

        refreshButton.addActionListener(e -> loadCategories());

        loadCategories();
    }

    private void editCategory(int row) {
        int id = (int) tableModel.getValueAt(row, 0);
        String currentName = (String) tableModel.getValueAt(row, 1);

        String newName = JOptionPane.showInputDialog(this, "Enter new category name:", currentName);
        if (newName == null) return; // user clicked Cancel

        try {
            categoryService.updateCategory(id, newName);
            JOptionPane.showMessageDialog(this, "Category updated successfully!");
            loadCategories();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCategory(int row) {
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete category '" + name + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            categoryService.deleteCategory(id);
            JOptionPane.showMessageDialog(this, "Category deleted successfully!");
            loadCategories();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCategories() {
        try {
            tableModel.setRowCount(0);
            List<Category> categories = categoryService.getAllCategories();
            for (Category c : categories) {
                tableModel.addRow(new Object[]{c.getCategoryId(), c.getCategoryName(), ""});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}