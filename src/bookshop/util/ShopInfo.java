package bookshop.util;

import java.util.ArrayList;
import java.util.List;

/**
 * The shop details printed at the top of every PDF report and sales bill.
 * Change the values below to match your shop. Leave a value as "" (empty)
 * and that line is simply not printed.
 */
public class ShopInfo {

    public static final String NAME = "Bookshop";
    public static final String ADDRESS = "";   // for example: "No. 12, Main Street, Negombo"
    public static final String PHONE = "";     // for example: "031 222 3333"
    public static final String EMAIL = "";     // for example: "hello@mybookshop.lk"

    /** The address, phone and email lines that are not empty. */
    public static List<String> contactLines() {
        List<String> lines = new ArrayList<>();
        if (!ADDRESS.isEmpty()) {
            lines.add(ADDRESS);
        }
        if (!PHONE.isEmpty()) {
            lines.add("Tel: " + PHONE);
        }
        if (!EMAIL.isEmpty()) {
            lines.add(EMAIL);
        }
        return lines;
    }
}