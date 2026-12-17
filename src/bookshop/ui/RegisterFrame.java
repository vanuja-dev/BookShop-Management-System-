package bookshop.ui;

import bookshop.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class RegisterFrame extends JFrame {

    private AuthService authService = new AuthService();

    private JTextField usernameField;
    private JTextField fullNameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JRadioButton adminRadio;
    private JRadioButton staffRadio;

    public RegisterFrame() {
        setTitle("Register New Account");
        setSize(540, 740);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel background = new BackgroundPanel(Theme.BG_TOP, Theme.BG_BOTTOM);
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        JPanel card = Theme.card();

        JLabel title = new JLabel("CREATE ACCOUNT", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 24));
        title.setForeground(Theme.GOLD);

        usernameField = new JTextField();
        usernameField.putClientProperty("JTextField.placeholderText", "Choose a username");
        Theme.styleField(usernameField);

        fullNameField = new JTextField();
        fullNameField.putClientProperty("JTextField.placeholderText", "Your full name");
        Theme.styleField(fullNameField);

        passwordField = new JPasswordField();
        passwordField.putClientProperty("JPasswordField.showRevealButton", true);
        Theme.styleField(passwordField);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.putClientProperty("JPasswordField.showRevealButton", true);
        Theme.styleField(confirmPasswordField);

        adminRadio = new JRadioButton("Admin");
        staffRadio = new JRadioButton("Staff", true); // Staff is the default choice
        adminRadio.setOpaque(false);
        staffRadio.setOpaque(false);
        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(adminRadio);
        roleGroup.add(staffRadio);
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rolePanel.setOpaque(false);
        rolePanel.add(adminRadio);
        rolePanel.add(Box.createHorizontalStrut(20));
        rolePanel.add(staffRadio);

        JButton registerButton = new JButton("REGISTER");
        Theme.bigButton(registerButton);

        Theme.addRow(card, title, 0);
        Theme.addRow(card, Theme.goldLine(), 14);
        Theme.addRow(card, Theme.fieldLabel("Username"), 22);
        Theme.addRow(card, usernameField, 6);
        Theme.addRow(card, Theme.fieldLabel("Full name"), 14);
        Theme.addRow(card, fullNameField, 6);
        Theme.addRow(card, Theme.fieldLabel("Password"), 14);
        Theme.addRow(card, passwordField, 6);
        Theme.addRow(card, Theme.fieldLabel("Confirm password"), 14);
        Theme.addRow(card, confirmPasswordField, 6);
        Theme.addRow(card, Theme.fieldLabel("Role"), 14);
        Theme.addRow(card, rolePanel, 6);
        Theme.addRow(card, registerButton, 24);

        background.add(card);

        registerButton.addActionListener(e -> attemptRegister());
        confirmPasswordField.addActionListener(e -> attemptRegister());
        getRootPane().setDefaultButton(registerButton);
    }

    private void attemptRegister() {
        String username = usernameField.getText();
        String fullName = fullNameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String role = adminRadio.isSelected() ? "Admin" : "Staff";

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            authService.register(username, password, fullName, role);
            JOptionPane.showMessageDialog(this,
                    "Account created successfully! You can now log in as " + role + ".");
            this.dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}