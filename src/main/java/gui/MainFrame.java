package gui;

import javax.swing.*;
import java.awt.*;
import db.UserDAO;
import models.User;
import java.sql.SQLException;

public class MainFrame extends JFrame {

    
    public MainFrame() {
        setTitle("Personal Finance Manager");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(new Color(32, 53, 77));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel heading = new JLabel("Finance Manager", SwingConstants.CENTER);
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(heading);
        sidebar.add(Box.createVerticalStrut(20));

        add(sidebar, BorderLayout.WEST);
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(new Color(245, 246, 248));
        userPanel.setBorder(
        BorderFactory.createEmptyBorder(5, 10, 5, 25)
        );

        JLabel userLabel = new JLabel("Select User:");
        JComboBox<User> userComboBox = new JComboBox<>();

        userComboBox.setPreferredSize(new Dimension(180, 30));

        userPanel.add(userLabel);
        userPanel.add(userComboBox);

        UserDAO userDAO = new UserDAO();

    try {
        for (User user : userDAO.getAllUsers()) {
            userComboBox.addItem(user);
        }
        } catch (SQLException e) {
        JOptionPane.showMessageDialog(
        this,
        "Unable to load users: " + e.getMessage(),
        "Database Error",
        JOptionPane.ERROR_MESSAGE
        );
        }
        JButton dashboardButton = new JButton("Dashboard");
        JButton accountsButton = new JButton("Accounts");
        JButton transactionsButton = new JButton("Transactions");
        JButton categoriesButton = new JButton("Categories");
        JButton recurringButton = new JButton("Recurring Payments");
        JButton reportsButton = new JButton("Reports");

        JButton[] buttons = {
        dashboardButton,
        accountsButton,
        transactionsButton,
        categoriesButton,
        recurringButton,
        reportsButton
        };

    for (JButton button : buttons) {
        styleButton(button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
        }

        CardLayout cardLayout = new CardLayout();
        JPanel contentPanel = new JPanel(cardLayout);

        JPanel mainContent = new JPanel(new BorderLayout());

        mainContent.add(userPanel, BorderLayout.NORTH);
        mainContent.add(contentPanel, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);

        // Initialize all panels
DashboardPanel dashboardPanel = new DashboardPanel();
AccountsPanel accountsPanel = new AccountsPanel();
TransactionsPanel transactionsPanel = new TransactionsPanel();
CategoriesPanel categoriesPanel = new CategoriesPanel();
RecurringPaymentsPanel recurringPanel = new RecurringPaymentsPanel();
ReportsPanel reportsPanel = new ReportsPanel();

// Register panels with CardLayout
contentPanel.add(dashboardPanel, "Dashboard");
contentPanel.add(accountsPanel, "Accounts");
contentPanel.add(transactionsPanel, "Transactions");
contentPanel.add(categoriesPanel, "Categories");
contentPanel.add(recurringPanel, "Recurring Payments");
contentPanel.add(reportsPanel, "Reports");

// Sidebar navigation
dashboardButton.addActionListener(e ->
    cardLayout.show(contentPanel, "Dashboard")
);

accountsButton.addActionListener(e ->
    cardLayout.show(contentPanel, "Accounts")
);

transactionsButton.addActionListener(e ->
    cardLayout.show(contentPanel, "Transactions")
);

categoriesButton.addActionListener(e ->
    cardLayout.show(contentPanel, "Categories")
);

recurringButton.addActionListener(e ->
    cardLayout.show(contentPanel, "Recurring Payments")
);

reportsButton.addActionListener(e ->
    cardLayout.show(contentPanel, "Reports")
);

// Refresh panels when selected user changes
// Refresh panels when selected user changes
userComboBox.addActionListener(e -> {

    User selectedUser = (User) userComboBox.getSelectedItem();

    if (selectedUser != null) {

        int userId = selectedUser.getId();

        dashboardPanel.refreshData(userId);
        accountsPanel.refreshData(userId);
        transactionsPanel.refreshData(userId);
        categoriesPanel.refreshData(userId);
        recurringPanel.refreshData(userId);
        reportsPanel.refreshData(userId);
    }
});

// Load initial user data
User initialUser = (User) userComboBox.getSelectedItem();

if (initialUser != null) {

    int userId = initialUser.getId();

    dashboardPanel.refreshData(userId);
    accountsPanel.refreshData(userId);
    transactionsPanel.refreshData(userId);
    categoriesPanel.refreshData(userId);
    recurringPanel.refreshData(userId);
    reportsPanel.refreshData(userId);
}

// Show dashboard on startup
cardLayout.show(contentPanel, "Dashboard");
    }

    private void styleButton(JButton button) {
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setPreferredSize(new Dimension(180, 45));
        button.setBackground(new Color(48, 75, 103));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void stylePanel(JPanel panel) {
        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );
        panel.setBackground(new Color(245, 246, 248));
    }

}