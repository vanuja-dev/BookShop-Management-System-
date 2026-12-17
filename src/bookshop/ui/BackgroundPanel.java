package bookshop.ui;

import javax.swing.*;
import java.awt.*;

/**
 * The gradient background used by every screen.
 *
 * The colors always come from Theme, so every screen matches and the
 * text colors (which are chosen for this dark background) are always readable.
 * The constructor with two colors is kept only so that older screens still compile;
 * the two colors you pass in are not used.
 */
public class BackgroundPanel extends JPanel {

    public BackgroundPanel() {
        setLayout(new BorderLayout());
    }

    public BackgroundPanel(Color ignoredTop, Color ignoredBottom) {
        this();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        GradientPaint gradient = new GradientPaint(0, 0, Theme.BG_TOP, 0, getHeight(), Theme.BG_BOTTOM);
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
}