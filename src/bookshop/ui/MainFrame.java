package bookshop.ui;

import bookshop.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {

    private User loggedInUser;

    public MainFrame(User loggedInUser) {
        this.loggedInUser = loggedInUser;

        setTitle("Bookshop Management System");
        setSize(960, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new BorderLayout(0, 25));
        background.setBorder(BorderFactory.createEmptyBorder(30, 45, 35, 45));
        setContentPane(background);

        background.add(buildHeader(), BorderLayout.NORTH);
        background.add(buildTiles(), BorderLayout.CENTER);
    }

    // ----- Top part: welcome message and gold line -----
    private JPanel buildHeader() {
        JPanel header = new JPanel(new GridLayout(3, 1, 0, 6));
        header.setOpaque(false);

        JLabel welcome = new JLabel("Welcome, " + loggedInUser.getFullName());
        welcome.setFont(Theme.TITLE_FONT);
        welcome.setForeground(Theme.GOLD);

        JLabel role = new JLabel("Signed in as " + loggedInUser.getRole()
                + "   |   Bookshop Management System");
        role.setFont(Theme.SUBTITLE_FONT);
        role.setForeground(Theme.IVORY);

        JPanel line = new JPanel();
        line.setBackground(Theme.GOLD);
        line.setPreferredSize(new Dimension(100, 2));
        JPanel lineWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        lineWrapper.setOpaque(false);
        lineWrapper.add(line);

        header.add(welcome);
        header.add(role);
        header.add(lineWrapper);
        return header;
    }

    // ----- Middle part: a 3 x 3 grid of big tiles -----
    private JPanel buildTiles() {
        JPanel grid = new JPanel(new GridLayout(3, 3, 18, 18));
        grid.setOpaque(false);

        grid.add(makeTile("Books", "Manage the catalog", e -> openBooks()));
        grid.add(makeTile("Customers", "Buyer records", e -> new CustomerFrame().setVisible(true)));
        grid.add(makeTile("Suppliers", "Book suppliers", e -> new SupplierFrame().setVisible(true)));
        grid.add(makeTile("Categories", "Book genres", e -> new CategoryFrame().setVisible(true)));
        grid.add(makeTile("New Sale", "Create a sale and bill", e -> new SalesFrame(loggedInUser).setVisible(true)));
        grid.add(makeTile("Sales History", "Past sales and bills", e -> new SalesHistoryFrame().setVisible(true)));
        grid.add(makeTile("Stock", "Check and restock", e -> new StockFrame().setVisible(true)));
        grid.add(makeTile("Reports", "Printable PDF reports", e -> new ReportsFrame(loggedInUser).setVisible(true)));
        grid.add(makeTile("Logout", "Sign out", e -> logout()));
        return grid;
    }

    private TileButton makeTile(String title, String subtitle, ActionListener action) {
        TileButton tile = new TileButton(title, subtitle);
        tile.addActionListener(action);
        return tile;
    }

    // ----- Actions used by both the tiles and the menu bar -----
    private void openBooks() {
        if (loggedInUser.canManageBooks()) {
            new BookFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Access denied. Only Admin users can manage books.",
                    "Permission Denied", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to log out?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }

    // ----- The menu bar at the top: only "Manage" and "Account" -----
    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu manageMenu = new JMenu("Manage");
        JMenuItem booksItem = new JMenuItem("Books");
        booksItem.addActionListener(e -> openBooks());
        JMenuItem customersItem = new JMenuItem("Customers");
        customersItem.addActionListener(e -> new CustomerFrame().setVisible(true));
        JMenuItem suppliersItem = new JMenuItem("Suppliers");
        suppliersItem.addActionListener(e -> new SupplierFrame().setVisible(true));
        JMenuItem categoriesItem = new JMenuItem("Categories");
        categoriesItem.addActionListener(e -> new CategoryFrame().setVisible(true));
        manageMenu.add(booksItem);
        manageMenu.add(customersItem);
        manageMenu.add(suppliersItem);
        manageMenu.add(categoriesItem);

        JMenu accountMenu = new JMenu("Account");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        accountMenu.add(logoutItem);
        accountMenu.add(exitItem);

        menuBar.add(manageMenu);
        menuBar.add(accountMenu);
        return menuBar;
    }
}