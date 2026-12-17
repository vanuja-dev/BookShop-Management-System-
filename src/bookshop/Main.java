package bookshop;

import bookshop.ui.LoginFrame;
import bookshop.ui.Theme;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        // Turn on the black-and-gold luxury theme BEFORE any window is created.
        Theme.install();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}