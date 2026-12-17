package bookshop.util;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A very small PDF writer built only with standard Java (no extra jar needed).
 *
 * It can draw text, lines and rectangles on one or more pages, using the two
 * fonts that every PDF viewer already has: Helvetica and Helvetica-Bold.
 *
 * All positions are in "points" (1 point = 1/72 inch). To keep things simple
 * for beginners, the Y position is measured from the TOP of the page.
 * A4 portrait = 595 x 842 points.
 *
 * Limitation: the built-in fonts only support English/Latin letters.
 * Other scripts (for example Sinhala) are printed as '?'.
 */
public class PdfDocument {

    private static final Charset WIN_ANSI = Charset.forName("windows-1252");

    // Width of every character from ASCII 32 (space) to 126 (~), in 1/1000 of the font size.
    private static final int[] HELVETICA = {
        278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584,
        278, 333, 278, 278, 556, 556, 556, 556, 556, 556, 556, 556,
        556, 556, 278, 278, 584, 584, 584, 556, 1015, 667, 667, 722,
        722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778,
        667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278,
        278, 278, 469, 556, 333, 556, 556, 500, 556, 556, 278, 556,
        556, 222, 222, 500, 222, 833, 556, 556, 556, 556, 333, 500,
        278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584
    };
    private static final int[] HELVETICA_BOLD = {
        278, 333, 474, 556, 556, 889, 722, 238, 333, 333, 389, 584,
        278, 333, 278, 278, 556, 556, 556, 556, 556, 556, 556, 556,
        556, 556, 333, 333, 584, 584, 584, 611, 975, 722, 722, 722,
        722, 667, 611, 778, 722, 278, 556, 722, 611, 833, 722, 778,
        667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 333,
        278, 333, 584, 556, 333, 556, 611, 556, 611, 556, 333, 611,
        611, 278, 278, 556, 278, 889, 611, 611, 611, 611, 389, 556,
        333, 611, 556, 778, 556, 556, 500, 389, 280, 389, 584
    };

    private final int width;
    private final int height;
    private final List<StringBuilder> pages = new ArrayList<>();
    private StringBuilder current;
    private String title = "Document";

    public PdfDocument(int width, int height) {
        this.width = width;
        this.height = height;
        newPage();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // ----- Pages -----

    public void newPage() {
        current = new StringBuilder();
        pages.add(current);
    }

    public int getPageCount() {
        return pages.size();
    }

    /** Go back to an earlier page (0 = first page), for example to add page numbers. */
    public void selectPage(int index) {
        current = pages.get(index);
    }

    // ----- Drawing -----

    /** Draws text. "baseline" is the Y of the bottom of the letters, measured from the top. */
    public void text(double x, double baseline, double size, boolean bold, Color color, String s) {
        if (s == null || s.isEmpty()) {
            return;
        }
        current.append("BT\n")
               .append(colorOp(color, false)).append('\n')
               .append(bold ? "/F2 " : "/F1 ").append(num(size)).append(" Tf\n")
               .append(num(x)).append(' ').append(num(height - baseline)).append(" Td\n")
               .append('(').append(escape(s)).append(") Tj\nET\n");
    }

    public void textRight(double xRight, double baseline, double size, boolean bold, Color color, String s) {
        text(xRight - textWidth(s, size, bold), baseline, size, bold, color, s);
    }

    public void textCenter(double xCenter, double baseline, double size, boolean bold, Color color, String s) {
        text(xCenter - textWidth(s, size, bold) / 2, baseline, size, bold, color, s);
    }

    public void line(double x1, double y1, double x2, double y2, double lineWidth, Color color) {
        current.append(colorOp(color, true)).append('\n')
               .append(num(lineWidth)).append(" w\n")
               .append(num(x1)).append(' ').append(num(height - y1)).append(" m ")
               .append(num(x2)).append(' ').append(num(height - y2)).append(" l S\n");
    }

    /** Draws a rectangle. Use null for "fill" or "stroke" to skip the inside or the border. */
    public void rect(double x, double top, double w, double h, Color fill, Color stroke, double lineWidth) {
        if (fill == null && stroke == null) {
            return;
        }
        if (fill != null) {
            current.append(colorOp(fill, false)).append('\n');
        }
        if (stroke != null) {
            current.append(colorOp(stroke, true)).append('\n')
                   .append(num(lineWidth)).append(" w\n");
        }
        current.append(num(x)).append(' ').append(num(height - top - h)).append(' ')
               .append(num(w)).append(' ').append(num(h)).append(" re ")
               .append(fill != null && stroke != null ? "B" : (fill != null ? "f" : "S"))
               .append('\n');
    }

    // ----- Measuring text -----

    public double textWidth(String s, double size, boolean bold) {
        if (s == null) {
            return 0;
        }
        int[] table = bold ? HELVETICA_BOLD : HELVETICA;
        double total = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            total += (c >= 32 && c <= 126) ? table[c - 32] : 556;
        }
        return total * size / 1000.0;
    }

    /** Splits text into lines that fit inside maxWidth. */
    public List<String> wrap(String text, double maxWidth, double size, boolean bold) {
        List<String> lines = new ArrayList<>();
        if (text == null) {
            text = "";
        }
        text = text.replace('\r', ' ').replace('\n', ' ').trim();
        if (text.isEmpty()) {
            lines.add("");
            return lines;
        }

        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            // A single word that is too long for one line is cut into pieces.
            while (textWidth(word, size, bold) > maxWidth) {
                int fit = 1;
                while (fit < word.length()
                        && textWidth(word.substring(0, fit + 1), size, bold) <= maxWidth) {
                    fit++;
                }
                if (line.length() > 0) {
                    lines.add(line.toString());
                    line.setLength(0);
                }
                lines.add(word.substring(0, fit));
                word = word.substring(fit);
            }
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (textWidth(candidate, size, bold) <= maxWidth) {
                line.setLength(0);
                line.append(candidate);
            } else {
                lines.add(line.toString());
                line.setLength(0);
                line.append(word);
            }
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    // ----- Saving -----

    public void save(File file) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        int pageCount = pages.size();

        write(out, "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n");

        // Objects: 1 catalog, 2 page list, 3 normal font, 4 bold font, 5 info,
        // then for every page: one page object and one content object.
        startObject(out, offsets, 1);
        write(out, "<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        startObject(out, offsets, 2);
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pageCount; i++) {
            kids.append(6 + 2 * i).append(" 0 R ");
        }
        write(out, "<< /Type /Pages /Kids [ " + kids + "] /Count " + pageCount + " >>\nendobj\n");

        startObject(out, offsets, 3);
        write(out, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        startObject(out, offsets, 4);
        write(out, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        startObject(out, offsets, 5);
        write(out, "<< /Title (" + escape(title) + ") /Producer (Bookshop Management System) >>\nendobj\n");

        for (int i = 0; i < pageCount; i++) {
            int pageObj = 6 + 2 * i;
            int contentObj = 7 + 2 * i;

            startObject(out, offsets, pageObj);
            write(out, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + width + " " + height + "] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentObj + " 0 R >>\nendobj\n");

            byte[] content = pages.get(i).toString().getBytes(WIN_ANSI);
            startObject(out, offsets, contentObj);
            write(out, "<< /Length " + content.length + " >>\nstream\n");
            out.write(content);
            write(out, "\nendstream\nendobj\n");
        }

        int xrefPosition = out.size();
        int objectCount = offsets.size() + 1;
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(objectCount).append('\n');
        xref.append("0000000000 65535 f \n");
        for (int offset : offsets) {
            xref.append(String.format(Locale.US, "%010d 00000 n \n", offset));
        }
        xref.append("trailer\n<< /Size ").append(objectCount).append(" /Root 1 0 R /Info 5 0 R >>\n");
        xref.append("startxref\n").append(xrefPosition).append("\n%%EOF\n");
        write(out, xref.toString());

        try (FileOutputStream fos = new FileOutputStream(file)) {
            out.writeTo(fos);
        }
    }

    // ----- Small helpers -----

    private static void startObject(ByteArrayOutputStream out, List<Integer> offsets, int number) throws IOException {
        offsets.add(out.size());
        write(out, number + " 0 obj\n");
    }

    private static void write(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(WIN_ANSI));
    }

    private static String num(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static String colorOp(Color c, boolean stroke) {
        return String.format(Locale.US, "%.3f %.3f %.3f %s",
                c.getRed() / 255.0, c.getGreen() / 255.0, c.getBlue() / 255.0, stroke ? "RG" : "rg");
    }

    /** Escapes the three characters that have a special meaning inside a PDF string. */
    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c < 32) {
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}