package bookshop.util;

import java.awt.Color;
import java.util.List;

/**
 * Draws a neat table (header row + data rows) on a PdfDocument.
 * Used by both the printed reports and the sales bill.
 */
public class PdfTable {

    // Print-friendly colors, shared by all PDFs
    public static final Color NAVY = new Color(26, 35, 66);
    public static final Color GOLD = new Color(184, 148, 40);
    public static final Color GREY = new Color(100, 100, 112);
    public static final Color TEXT = new Color(30, 30, 36);
    public static final Color HEADER_FILL = new Color(246, 238, 212);
    public static final Color ZEBRA = new Color(247, 247, 249);
    public static final Color RULE = new Color(222, 222, 228);

    private static final double FONT = 9.5;
    private static final double LINE_HEIGHT = 12.5;
    private static final double PAD = 5;
    private static final double HEADER_HEIGHT = 24;

    private final PdfDocument doc;
    private final String[] headers;
    private final char[] aligns;   // 'L' = left, 'R' = right, 'C' = center
    private final double[] colX;
    private final double[] colW;
    private final double x;
    private final double width;
    private int rowNumber = 0;

    public PdfTable(PdfDocument doc, double x, double width, String[] headers, double[] weights, char[] aligns) {
        this.doc = doc;
        this.x = x;
        this.width = width;
        this.headers = headers;
        this.aligns = aligns;

        double sum = 0;
        for (double w : weights) {
            sum += w;
        }
        colX = new double[headers.length];
        colW = new double[headers.length];
        double position = x;
        for (int i = 0; i < headers.length; i++) {
            colW[i] = width * weights[i] / sum;
            colX[i] = position;
            position += colW[i];
        }
    }

    /** Draws the header row at the given Y and returns the Y below it. */
    public double drawHeader(double y) {
        doc.rect(x, y, width, HEADER_HEIGHT, HEADER_FILL, null, 0);
        doc.line(x, y, x + width, y, 1, GOLD);
        doc.line(x, y + HEADER_HEIGHT, x + width, y + HEADER_HEIGHT, 1, GOLD);
        for (int i = 0; i < headers.length; i++) {
            drawCell(i, y + 16, 9.5, true, NAVY, headers[i]);
        }
        rowNumber = 0;
        return y + HEADER_HEIGHT;
    }

    /** How tall a row will be (long text wraps onto more lines). */
    public double rowHeight(String[] row) {
        int maxLines = 1;
        for (int i = 0; i < headers.length; i++) {
            List<String> lines = doc.wrap(cell(row, i), colW[i] - 2 * PAD, FONT, false);
            maxLines = Math.max(maxLines, lines.size());
        }
        return 2 * PAD + (maxLines - 1) * LINE_HEIGHT + FONT * 1.1;
    }

    /** Draws one data row at the given Y and returns the Y below it. */
    public double drawRow(double y, String[] row) {
        double height = rowHeight(row);
        if (rowNumber % 2 == 1) {
            doc.rect(x, y, width, height, ZEBRA, null, 0);
        }
        for (int i = 0; i < headers.length; i++) {
            List<String> lines = doc.wrap(cell(row, i), colW[i] - 2 * PAD, FONT, false);
            double baseline = y + PAD + FONT * 0.85;
            for (String line : lines) {
                drawCell(i, baseline, FONT, false, TEXT, line);
                baseline += LINE_HEIGHT;
            }
        }
        doc.line(x, y + height, x + width, y + height, 0.4, RULE);
        rowNumber++;
        return y + height;
    }

    private void drawCell(int column, double baseline, double size, boolean bold, Color color, String s) {
        char align = aligns[column];
        if (align == 'R') {
            doc.textRight(colX[column] + colW[column] - PAD, baseline, size, bold, color, s);
        } else if (align == 'C') {
            doc.textCenter(colX[column] + colW[column] / 2, baseline, size, bold, color, s);
        } else {
            doc.text(colX[column] + PAD, baseline, size, bold, color, s);
        }
    }

    private static String cell(String[] row, int index) {
        return (index < row.length && row[index] != null) ? row[index] : "";
    }
}