package bookshop.util;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Builds a complete, printable table report as a PDF:
 * shop name + report title on every page, a table that continues on new
 * pages when it is long, summary lines at the end, and "Page x of y" at the bottom.
 */
public class PdfTableReport {

    private static final double MARGIN_X = 40;
    private static final double MARGIN_TOP = 40;
    private static final double MARGIN_BOTTOM = 52;

    public static void create(File file, String title, String[] subtitleLines, boolean landscape,
                              String[] headers, double[] weights, char[] aligns,
                              List<String[]> rows, String[] summaryLines) throws IOException {

        PdfDocument doc = landscape ? new PdfDocument(842, 595) : new PdfDocument(595, 842);
        doc.setTitle(title);

        double contentWidth = doc.getWidth() - 2 * MARGIN_X;
        double bottomLimit = doc.getHeight() - MARGIN_BOTTOM;
        PdfTable table = new PdfTable(doc, MARGIN_X, contentWidth, headers, weights, aligns);

        double y = drawPageHeader(doc, title, contentWidth);
        for (String line : subtitleLines) {
            doc.text(MARGIN_X, y + 10, 9.5, false, PdfTable.GREY, line);
            y += 14;
        }
        y += 8;
        y = table.drawHeader(y);

        for (String[] row : rows) {
            if (y + table.rowHeight(row) > bottomLimit) {
                doc.newPage();
                y = drawPageHeader(doc, title, contentWidth) + 8;
                y = table.drawHeader(y);
            }
            y = table.drawRow(y, row);
        }

        if (rows.isEmpty()) {
            doc.textCenter(doc.getWidth() / 2.0, y + 30, 11, false, PdfTable.GREY, "No records found.");
            y += 40;
        }

        // Summary lines at the end (moved to a new page if there is no room)
        double summaryHeight = 26 + summaryLines.length * 16;
        if (y + summaryHeight > bottomLimit) {
            doc.newPage();
            y = drawPageHeader(doc, title, contentWidth) + 8;
        }
        y += 14;
        doc.line(MARGIN_X, y, MARGIN_X + contentWidth, y, 1.2, PdfTable.GOLD);
        y += 8;
        for (String line : summaryLines) {
            y += 16;
            doc.textRight(MARGIN_X + contentWidth, y, 10.5, true, PdfTable.NAVY, line);
        }

        // Page numbers (done last, when the total number of pages is known)
        int total = doc.getPageCount();
        for (int i = 0; i < total; i++) {
            doc.selectPage(i);
            double footerY = doc.getHeight() - 36;
            doc.line(MARGIN_X, footerY, MARGIN_X + contentWidth, footerY, 0.5, PdfTable.RULE);
            doc.text(MARGIN_X, footerY + 14, 8.5, false, PdfTable.GREY, ShopInfo.NAME + " - " + title);
            doc.textRight(MARGIN_X + contentWidth, footerY + 14, 8.5, false, PdfTable.GREY,
                    "Page " + (i + 1) + " of " + total);
        }

        doc.save(file);
    }

    /** Shop name on the left, report title on the right, gold line below. Returns the Y under the line. */
    private static double drawPageHeader(PdfDocument doc, String title, double contentWidth) {
        double baseline = MARGIN_TOP + 14;
        doc.text(MARGIN_X, baseline, 18, true, PdfTable.NAVY, ShopInfo.NAME);
        doc.textRight(MARGIN_X + contentWidth, baseline, 13, true, PdfTable.GOLD, title);
        double lineY = baseline + 12;
        doc.line(MARGIN_X, lineY, MARGIN_X + contentWidth, lineY, 1.5, PdfTable.GOLD);
        return lineY + 12;
    }
}