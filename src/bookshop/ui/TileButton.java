package bookshop.ui;

import javax.swing.*;
import java.awt.*;

/**
 * A large dashboard tile. It paints its own background and text, so the text
 * is always clearly visible: light text on a dark tile normally, and white
 * text on a slightly lighter tile when the mouse is over it.
 */
public class TileButton extends JButton {

    private final String title;
    private final String subtitle;

    public TileButton(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(subtitle);
        getAccessibleContext().setAccessibleName(title);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        boolean pressed = getModel().isPressed();
        boolean hover = getModel().isRollover() || isFocusOwner();

        // Tile background and gold border
        g2.setColor(pressed ? Theme.TILE_PRESSED : (hover ? Theme.TILE_HOVER : Theme.TILE));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 26, 26);
        g2.setColor(hover ? Theme.GOLD_LIGHT : Theme.GOLD_DARK);
        g2.setStroke(new BasicStroke(hover ? 2f : 1.2f));
        g2.drawRoundRect(1, 1, w - 3, h - 3, 26, 26);

        // Title (large serif) and subtitle (small), centered together
        Font titleFont = new Font("Georgia", Font.BOLD, 19);
        Font subtitleFont = new Font("Segoe UI", Font.PLAIN, 12);
        FontMetrics titleMetrics = g2.getFontMetrics(titleFont);
        FontMetrics subtitleMetrics = g2.getFontMetrics(subtitleFont);

        int gap = 8;
        int blockHeight = titleMetrics.getAscent() + gap + subtitleMetrics.getAscent();
        int top = (h - blockHeight) / 2;
        int titleBaseline = top + titleMetrics.getAscent();
        int subtitleBaseline = titleBaseline + gap + subtitleMetrics.getAscent();

        g2.setFont(titleFont);
        g2.setColor(hover ? Color.WHITE : Theme.GOLD_LIGHT);
        g2.drawString(title, (w - titleMetrics.stringWidth(title)) / 2, titleBaseline);

        g2.setFont(subtitleFont);
        g2.setColor(hover ? Theme.IVORY : Theme.MUTED);
        g2.drawString(subtitle, (w - subtitleMetrics.stringWidth(subtitle)) / 2, subtitleBaseline);

        g2.dispose();
    }
}