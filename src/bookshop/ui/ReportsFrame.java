package bookshop.ui;

import bookshop.model.User;
import bookshop.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * The Reports screen: every button creates a printable PDF from the real data in the database.
 */
public class ReportsFrame extends JFrame {

    private final User loggedInUser;
    private final ReportService reportService = new ReportService();

    private JTextField fromField;
    private JTextField toField;

    public ReportsFrame(User loggedInUser) {
        this.loggedInUser = loggedInUser;

        setTitle("Reports");
        setSize(640, 640);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        JPanel card = Theme.card();

        JLabel title = new JLabel("REPORTS", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 26));
        title.setForeground(Theme.GOLD);

        JLabel subtitle = new JLabel("Create printable PDF reports", SwingConstants.CENTER);
        subtitle.setFont(Theme.SUBTITLE_FONT);
        subtitle.setForeground(Theme.IVORY);

        // Sales report with an optional date range
        fromField = new JTextField();
        fromField.putClientProperty("JTextField.placeholderText", "yyyy-mm-dd");
        toField = new JTextField();
        toField.putClientProperty("JTextField.placeholderText", "yyyy-mm-dd");

        JPanel dates = new JPanel(new GridLayout(2, 2, 14, 4));
        dates.setOpaque(false);
        dates.add(Theme.fieldLabel("From date (optional)"));
        dates.add(Theme.fieldLabel("To date (optional)"));
        dates.add(fromField);
        dates.add(toField);

        JButton salesButton = new JButton("CREATE SALES REPORT (PDF)");
        Theme.bigButton(salesButton);
        salesButton.addActionListener(e -> createSalesReport());

        // The other reports in a 2 x 2 grid
        JButton stockButton = new JButton("Stock Report");
        JButton catalogueButton = new JButton("Book Catalogue");
        JButton customersButton = new JButton("Customer List");
        JButton suppliersButton = new JButton("Supplier List");

        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setOpaque(false);
        for (JButton b : new JButton[]{stockButton, catalogueButton, customersButton, suppliersButton}) {
            b.setPreferredSize(new Dimension(150, 42));
            grid.add(b);
        }

        stockButton.addActionListener(e -> PdfActions.saveWithDialog(this,
                "Stock_Report_" + LocalDate.now() + ".pdf",
                file -> reportService.createStockReport(file, loggedInUser.getFullName())));
        catalogueButton.addActionListener(e -> PdfActions.saveWithDialog(this,
                "Book_Catalogue_" + LocalDate.now() + ".pdf",
                file -> reportService.createBookCatalogueReport(file, loggedInUser.getFullName())));
        customersButton.addActionListener(e -> PdfActions.saveWithDialog(this,
                "Customer_List_" + LocalDate.now() + ".pdf",
                file -> reportService.createCustomerReport(file, loggedInUser.getFullName())));
        suppliersButton.addActionListener(e -> PdfActions.saveWithDialog(this,
                "Supplier_List_" + LocalDate.now() + ".pdf",
                file -> reportService.createSupplierReport(file, loggedInUser.getFullName())));

        Theme.addRow(card, title, 0);
        Theme.addRow(card, subtitle, 2);
        Theme.addRow(card, Theme.goldLine(), 14);
        Theme.addRow(card, Theme.fieldLabel("Sales report"), 24);
        Theme.addRow(card, dates, 6);
        Theme.addRow(card, salesButton, 14);
        Theme.addRow(card, Theme.fieldLabel("Other reports"), 28);
        Theme.addRow(card, grid, 8);

        background.add(card);
    }

    private void createSalesReport() {
        LocalDate from;
        LocalDate to;
        try {
            from = parseDate(fromField.getText());
            to = parseDate(toField.getText());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please type dates like 2026-10-18 (year-month-day), or leave them empty.",
                    "Invalid date", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (from != null && to != null && from.isAfter(to)) {
            JOptionPane.showMessageDialog(this,
                    "The 'From' date must not be after the 'To' date.",
                    "Invalid date range", JOptionPane.ERROR_MESSAGE);
            return;
        }

        PdfActions.saveWithDialog(this, "Sales_Report_" + LocalDate.now() + ".pdf",
                file -> reportService.createSalesReport(file, from, to, loggedInUser.getFullName()));
    }

    /** Empty text means "no limit" (null). */
    private LocalDate parseDate(String text) {
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : LocalDate.parse(trimmed);
    }
}