package bookshop.util;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds a professional sales bill (invoice) as an A4 PDF.
 */
public class PdfInvoice {

    /** One book line on the bill. */
    public static class Line {
        public final String title;
        public final String isbn;
        public final int quantity;
        public final double unitPrice;

        public Line(String title, String isbn, int quantity, double unitPrice) {
            this.title = title;
            this.isbn = isbn;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public double getAmount() {
            return quantity * unitPrice;
        }
    }

    /** Everything printed on the bill. */
    public static class Data {
        public String invoiceNo = "";
        public String dateText = "";
        public String customerName = "";
        public String customerPhone = "";
        public String customerEmail = "";
        public String customerAddress = "";
        public String servedBy = "";
        public double total;
        public final List<Line> lines = new ArrayList<>();
    }

    private static final double LEFT = 45;
    private static final double RIGHT = 550;
    private static final double BOTTOM_LIMIT = 842 - 62;

    public static void create(File file, Data d) throws IOException {
        PdfDocument doc = new PdfDocument(595, 842);
        doc.setTitle("Invoice " + d.invoiceNo);

        String[] headers = {"#", "Book Title", "ISBN", "Qty", "Unit Price (Rs.)", "Amount (Rs.)"};
        double[] weights = {26, 200, 90, 36, 78, 78};
        char[] aligns = {'C', 'L', 'L', 'C', 'R', 'R'};
        PdfTable table = new PdfTable(doc, LEFT, RIGHT - LEFT, headers, weights, aligns);

        double y = drawHeader(doc, d);
        y = drawParties(doc, d, y + 20);
        y = table.drawHeader(y + 8);

        int number = 1;
        int totalQuantity = 0;
        for (Line line : d.lines) {
            String[] row = {
                String.valueOf(number++), line.title, line.isbn, String.valueOf(line.quantity),
                money(line.unitPrice), money(line.getAmount())
            };
            totalQuantity += line.quantity;

            if (y + table.rowHeight(row) > BOTTOM_LIMIT) {
                doc.newPage();
                y = drawContinuationHeader(doc, d);
                y = table.drawHeader(y + 8);
            }
            y = table.drawRow(y, row);
        }

        // Totals, "thank you" message (moved to a new page if there is no room)
        if (y + 140 > BOTTOM_LIMIT) {
            doc.newPage();
            y = drawContinuationHeader(doc, d);
        }
        y += 16;
        doc.textRight(RIGHT, y + 10, 10, false, PdfTable.TEXT,
                "Titles: " + d.lines.size() + "      Total quantity: " + totalQuantity);
        y += 24;

        double boxWidth = 250;
        double boxHeight = 32;
        doc.rect(RIGHT - boxWidth, y, boxWidth, boxHeight, PdfTable.HEADER_FILL, PdfTable.GOLD, 1);
        doc.text(RIGHT - boxWidth + 12, y + 21, 11, true, PdfTable.NAVY, "GRAND TOTAL (Rs.)");
        doc.textRight(RIGHT - 12, y + 21, 13, true, PdfTable.NAVY, money(d.total));
        y += boxHeight + 40;

        double middle = (LEFT + RIGHT) / 2;
        doc.textCenter(middle, y, 12, true, PdfTable.NAVY, "Thank you for shopping with us!");
        doc.textCenter(middle, y + 15, 8.5, false, PdfTable.GREY, "This is a computer-generated invoice.");

        // Footer on every page
        int pageCount = doc.getPageCount();
        for (int i = 0; i < pageCount; i++) {
            doc.selectPage(i);
            double footerY = doc.getHeight() - 38;
            doc.line(LEFT, footerY, RIGHT, footerY, 0.5, PdfTable.RULE);
            doc.text(LEFT, footerY + 14, 8.5, false, PdfTable.GREY, "Invoice " + d.invoiceNo);
            doc.textRight(RIGHT, footerY + 14, 8.5, false, PdfTable.GREY, "Page " + (i + 1) + " of " + pageCount);
        }

        doc.save(file);
    }

    /** Shop name + contact lines on the left, "INVOICE" and number/date on the right. */
    private static double drawHeader(PdfDocument doc, Data d) {
        double leftY = 70;
        doc.text(LEFT, leftY, 22, true, PdfTable.NAVY, ShopInfo.NAME);
        for (String contact : ShopInfo.contactLines()) {
            leftY += 14;
            doc.text(LEFT, leftY, 9.5, false, PdfTable.GREY, contact);
        }

        doc.textRight(RIGHT, 70, 26, true, PdfTable.GOLD, "INVOICE");
        double rightY = 92;
        doc.textRight(RIGHT, rightY, 10, true, PdfTable.NAVY, "Invoice No:  " + d.invoiceNo);
        rightY += 15;
        doc.textRight(RIGHT, rightY, 10, false, PdfTable.TEXT, "Date:  " + d.dateText);

        double lineY = Math.max(leftY, rightY) + 16;
        doc.line(LEFT, lineY, RIGHT, lineY, 1.5, PdfTable.GOLD);
        return lineY;
    }

    /** A smaller header for pages 2, 3 ... of a long bill. */
    private static double drawContinuationHeader(PdfDocument doc, Data d) {
        doc.text(LEFT, 60, 14, true, PdfTable.NAVY, ShopInfo.NAME);
        doc.textRight(RIGHT, 60, 11, true, PdfTable.GOLD, "Invoice " + d.invoiceNo + " (continued)");
        doc.line(LEFT, 72, RIGHT, 72, 1.5, PdfTable.GOLD);
        return 72 + 8;
    }

    /** "BILLED TO" (customer) on the left, "SERVED BY" (staff) on the right. */
    private static double drawParties(PdfDocument doc, Data d, double y) {
        double rightColumn = 340;
        doc.text(LEFT, y, 8.5, true, PdfTable.GREY, "BILLED TO");
        doc.text(rightColumn, y, 8.5, true, PdfTable.GREY, "SERVED BY");

        double leftY = y + 16;
        doc.text(LEFT, leftY, 11.5, true, PdfTable.NAVY, d.customerName.isEmpty() ? "-" : d.customerName);
        if (!d.customerPhone.isEmpty()) {
            leftY += 13;
            doc.text(LEFT, leftY, 9.5, false, PdfTable.TEXT, "Tel: " + d.customerPhone);
        }
        if (!d.customerEmail.isEmpty()) {
            leftY += 13;
            doc.text(LEFT, leftY, 9.5, false, PdfTable.TEXT, d.customerEmail);
        }
        if (!d.customerAddress.isEmpty()) {
            for (String addressLine : doc.wrap(d.customerAddress, 270, 9.5, false)) {
                leftY += 13;
                doc.text(LEFT, leftY, 9.5, false, PdfTable.TEXT, addressLine);
            }
        }

        doc.text(rightColumn, y + 16, 11.5, true, PdfTable.NAVY, d.servedBy.isEmpty() ? "-" : d.servedBy);
        return Math.max(leftY, y + 16) + 8;
    }

    private static String money(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}