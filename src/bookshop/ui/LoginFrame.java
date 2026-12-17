package bookshop.ui;

import bookshop.model.User;
import bookshop.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private AuthService authService = new AuthService();
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Bookshop Management System - Login");
        setSize(540, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel background = new BackgroundPanel(Theme.BG_TOP, Theme.BG_BOTTOM);
        background.setLayout(new GridBagLayout()); // centers the card
        setContentPane(background);

        JPanel card = Theme.card();

        JLabel title = new JLabel("BOOKSHOP", SwingConstants.CENTER);
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.GOLD);

        JLabel subtitle = new JLabel("Management System", SwingConstants.CENTER);
        subtitle.setFont(Theme.SUBTITLE_FONT);
        subtitle.setForeground(Theme.IVORY);

        usernameField = new JTextField();
        usernameField.putClientProperty("JTextField.placeholderText", "Enter your username");
        Theme.styleField(usernameField);

        passwordField = new JPasswordField();
        passwordField.putClientProperty("JTextField.placeholderText", "Enter your password");
        passwordField.putClientProperty("JPasswordField.showRevealButton", true); // little eye icon
        Theme.styleField(passwordField);

        JButton loginButton = new JButton("SIGN IN");
        Theme.bigButton(loginButton);

        // A plain text-style button for registering
        JButton registerButton = new JButton("New here? Create an account");
        registerButton.setContentAreaFilled(false);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.setForeground(Theme.GOLD_LIGHT);
        registerButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Theme.addRow(card, title, 0);
        Theme.addRow(card, subtitle, 2);
        Theme.addRow(card, Theme.goldLine(), 14);
        Theme.addRow(card, Theme.fieldLabel("Username"), 26);
        Theme.addRow(card, usernameField, 6);
        Theme.addRow(card, Theme.fieldLabel("Password"), 16);
        Theme.addRow(card, passwordField, 6);
        Theme.addRow(card, loginButton, 26);
        Theme.addRow(card, registerButton, 10);

        background.add(card);

        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        registerButton.addActionListener(e -> new RegisterFrame().setVisible(true));
        getRootPane().setDefaultButton(loginButton); // Enter key presses SIGN IN
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.login(username, password);
            JOptionPane.showMessageDialog(this,
                    "Welcome, " + user.getFullName() + " (" + user.getRole() + ")");

            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);

            this.dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}