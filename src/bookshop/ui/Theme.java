package bookshop.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;

/**
 * Theme holds the "luxury" colors, fonts and small helper methods used by
 * every screen. Change a color here and the whole system changes with it.
 *
 * Rule used for every color pair below: text must be easy to read on the
 * color behind it (contrast ratio of at least 4.5 to 1).
 */
public class Theme {

    // ----- Colors (black and gold) -----
    public static final Color BG_TOP = new Color(14, 17, 28);          // deep midnight
    public static final Color BG_BOTTOM = new Color(38, 42, 58);       // soft charcoal blue
    public static final Color CARD = new Color(26, 29, 42);            // card / panel color
    public static final Color FIELD = new Color(36, 41, 60);           // inside text boxes
    public static final Color GOLD = new Color(212, 175, 55);          // main gold
    public static final Color GOLD_LIGHT = new Color(236, 208, 120);   // highlight text
    public static final Color GOLD_DARK = new Color(150, 120, 35);     // borders only (not text background)
    public static final Color SELECTION = new Color(118, 90, 22);      // selected rows / menu items
    public static final Color BUTTON_PRESSED = new Color(186, 152, 44);
    public static final Color IVORY = new Color(245, 240, 225);        // main text
    public static final Color MUTED = new Color(176, 181, 196);        // small labels
    public static final Color PLACEHOLDER = new Color(150, 156, 175);  // hint text inside empty boxes

    // Dashboard tiles
    public static final Color TILE = new Color(30, 34, 50);
    public static final Color TILE_HOVER = new Color(48, 54, 80);
    public static final Color TILE_PRESSED = new Color(58, 64, 94);

    // ----- Fonts -----
    public static final Font TITLE_FONT = new Font("Georgia", Font.BOLD, 30);
    public static final Font SUBTITLE_FONT = new Font("Georgia", Font.ITALIC, 14);
    public static final Font SMALL_LABEL_FONT = new Font("Segoe UI", Font.BOLD, 11);

    /** Call this ONE time in Main, before any window is created. */
    public static void install() {
        // Gold accent for focus rings, default buttons, etc. (must come BEFORE setup)
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#D4AF37"));
        FlatDarkLaf.setup();

        Color buttonText = new Color(25, 22, 10);
        Color hoverMenu = new Color(50, 56, 82);
        Color tableHeaderBg = new Color(14, 16, 26);

        // Rounded corners
        UIManager.put("Button.arc", 14);
        UIManager.put("Component.arc", 14);
        UIManager.put("TextComponent.arc", 14);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));

        // Gold buttons with dark text (normal, hover, pressed and disabled all readable)
        UIManager.put("Button.background", GOLD);
        UIManager.put("Button.foreground", buttonText);
        UIManager.put("Button.hoverBackground", GOLD_LIGHT);
        UIManager.put("Button.pressedBackground", BUTTON_PRESSED);
        UIManager.put("Button.disabledBackground", new Color(60, 64, 80));
        UIManager.put("Button.disabledText", new Color(178, 183, 198));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));

        // Panels, labels and dialogs
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Label.foreground", IVORY);
        UIManager.put("OptionPane.messageForeground", IVORY);
        UIManager.put("TitledBorder.titleColor", GOLD);
        UIManager.put("RadioButton.foreground", IVORY);
        UIManager.put("CheckBox.foreground", IVORY);
        UIManager.put("ToolTip.background", hoverMenu);
        UIManager.put("ToolTip.foreground", IVORY);

        // Text boxes: typed text, hint text, read-only boxes and disabled boxes
        String[] textBoxes = {"TextField", "PasswordField", "FormattedTextField", "TextArea"};
        for (String box : textBoxes) {
            UIManager.put(box + ".background", FIELD);
            UIManager.put(box + ".foreground", IVORY);
            UIManager.put(box + ".caretForeground", GOLD);
            UIManager.put(box + ".selectionBackground", SELECTION);
            UIManager.put(box + ".selectionForeground", Color.WHITE);
            UIManager.put(box + ".placeholderForeground", PLACEHOLDER);
            UIManager.put(box + ".inactiveBackground", FIELD);      // read-only boxes, like "Selected ID"
            UIManager.put(box + ".inactiveForeground", IVORY);
            UIManager.put(box + ".disabledBackground", FIELD);
            UIManager.put(box + ".disabledForeground", MUTED);
        }
        UIManager.put("Component.focusColor", GOLD);
        UIManager.put("Component.focusedBorderColor", GOLD);
        UIManager.put("Component.borderColor", new Color(90, 96, 120));

        // Drop-down boxes (such as the customer list) and lists
        UIManager.put("ComboBox.background", FIELD);
        UIManager.put("ComboBox.foreground", IVORY);
        UIManager.put("ComboBox.buttonArrowColor", GOLD);
        UIManager.put("ComboBox.selectionBackground", SELECTION);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.disabledBackground", FIELD);
        UIManager.put("ComboBox.disabledForeground", MUTED);
        UIManager.put("List.background", FIELD);
        UIManager.put("List.foreground", IVORY);
        UIManager.put("List.selectionBackground", SELECTION);
        UIManager.put("List.selectionForeground", Color.WHITE);

        // Tables
        UIManager.put("Table.background", new Color(22, 25, 37));
        UIManager.put("Table.foreground", IVORY);
        UIManager.put("Table.alternateRowColor", new Color(30, 34, 49));
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.gridColor", new Color(50, 54, 72));
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("TableHeader.background", tableHeaderBg);
        UIManager.put("TableHeader.foreground", GOLD);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("TableHeader.bottomSeparatorColor", GOLD);

        // Menu bar: text stays visible when normal, hovered and opened
        UIManager.put("MenuBar.background", tableHeaderBg);
        UIManager.put("MenuBar.foreground", IVORY);
        UIManager.put("MenuBar.hoverBackground", hoverMenu);
        UIManager.put("Menu.foreground", IVORY);
        UIManager.put("Menu.selectionBackground", SELECTION);
        UIManager.put("Menu.selectionForeground", Color.WHITE);
        UIManager.put("MenuItem.foreground", IVORY);
        UIManager.put("MenuItem.selectionBackground", SELECTION);
        UIManager.put("MenuItem.selectionForeground", Color.WHITE);
        UIManager.put("PopupMenu.background", CARD);
    }

    // ----- Small helpers used by Login, Register, Reports and other screens -----

    /** A dark "card" with a thin gold border, laid out with GridBagLayout. */
    public static JPanel card() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD, 1),
                BorderFactory.createEmptyBorder(32, 44, 32, 44)));
        return card;
    }

    /** Adds one component as a new full-width row at the bottom of a card. */
    public static void addRow(JPanel card, Component component, int topGap) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = card.getComponentCount(); // next free row
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(topGap, 0, 0, 0);
        card.add(component, gc);
    }

    /** Small grey capital letters above a text box, like "USERNAME". */
    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text.toUpperCase());
        label.setFont(SMALL_LABEL_FONT);
        label.setForeground(MUTED);
        return label;
    }

    /** A short gold line used as a decoration under titles. */
    public static JPanel goldLine() {
        JPanel line = new JPanel();
        line.setBackground(GOLD);
        line.setPreferredSize(new Dimension(70, 2));

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(line);
        return wrapper;
    }

    /** Makes a text box taller and easier to click. */
    public static void styleField(JTextField field) {
        field.setPreferredSize(new Dimension(320, 40));
    }

    /** Makes a button large, for main actions like SIGN IN. */
    public static void bigButton(JButton button) {
        button.setPreferredSize(new Dimension(320, 44));
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }
}