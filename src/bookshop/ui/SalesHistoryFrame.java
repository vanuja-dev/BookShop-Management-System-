package bookshop.ui;

import bookshop.dao.SaleDAO;
import bookshop.service.ReportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SalesHistoryFrame extends JFrame {

    private SaleDAO saleDAO = new SaleDAO();
    private ReportService reportService = new ReportService();
    private DefaultTableModel salesTableModel;
    private DefaultTableModel itemsTableModel;
    private JTable salesTable;
    private JTable itemsTable;
    private JButton billButton;

    public SalesHistoryFrame() {
        setTitle("Sales History");
        setSize(780, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        BackgroundPanel background = new BackgroundPanel();
        setContentPane(background);

        salesTableModel = new DefaultTableModel(
                new Object[]{"Sale ID", "Date", "Customer", "Sold By", "Total"}, 0);
        salesTable = new JTable(salesTableModel);
        JScrollPane salesScroll = new JScrollPane(salesTable);
        salesScroll.setOpaque(false);
        salesScroll.getViewport().setOpaque(false);
        salesScroll.setBorder(BorderFactory.createTitledBorder("All Sales (click a row to see items)"));

        itemsTableModel = new DefaultTableModel(new Object[]{"Book Title", "Qty", "Unit Price", "Subtotal"}, 0);
        itemsTable = new JTable(itemsTableModel);
        JScrollPane itemsScroll = new JScrollPane(itemsTable);
        itemsScroll.setOpaque(false);
        itemsScroll.getViewport().setOpaque(false);
        itemsScroll.setBorder(BorderFactory.createTitledBorder("Items in Selected Sale"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, salesScroll, itemsScroll);
        splitPane.setDividerLocation(250);
        splitPane.setOpaque(false);

        JButton refreshButton = new JButton("Refresh");
        billButton = new JButton("Bill of Selected Sale (PDF)");
        billButton.setEnabled(false); // enabled when a sale is selected
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.add(billButton);
        bottomPanel.add(refreshButton);

        background.add(splitPane, BorderLayout.CENTER);
        background.add(bottomPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadSales());
        billButton.addActionListener(e -> createBillForSelectedSale());

        salesTable.getSelectionModel().addListSelectionListener(e -> {
            int row = salesTable.getSelectedRow();
            if (row >= 0) {
                int saleId = (int) salesTableModel.getValueAt(row, 0);
                loadItemsForSale(saleId);
                billButton.setEnabled(true);
            }
        });

        loadSales();
    }

    private void createBillForSelectedSale() {
        int row = salesTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please click a sale first.");
            return;
        }
        int saleId = (int) salesTableModel.getValueAt(row, 0);
        PdfActions.saveWithDialog(this,
                "Invoice_" + ReportService.invoiceNumber(saleId) + ".pdf",
                file -> reportService.createInvoice(saleId, file));
    }

    private void loadSales() {
        try {
            salesTableModel.setRowCount(0);
            itemsTableModel.setRowCount(0);
            billButton.setEnabled(false);
            List<Object[]> sales = saleDAO.getAllSalesSummary();
            for (Object[] row : sales) {
                salesTableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadItemsForSale(int saleId) {
        try {
            itemsTableModel.setRowCount(0);
            List<Object[]> items = saleDAO.getSaleItemDetails(saleId);
            for (Object[] row : items) {
                itemsTableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}