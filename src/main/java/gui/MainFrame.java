package gui;

import javax.swing.*;
import java.awt.*;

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

        add(contentPanel, BorderLayout.CENTER);

        DashboardPanel dashboardPanel = new DashboardPanel();

        contentPanel.add(dashboardPanel, "Dashboard");
        dashboardButton.addActionListener(e ->
        cardLayout.show(contentPanel, "Dashboard"));

        JPanel accountsPanel = new JPanel(new BorderLayout());
        stylePanel(accountsPanel);

        JLabel accountsTitle = new JLabel("Accounts");
        accountsTitle.setFont(new Font("SansSerif", Font.BOLD, 26));

        accountsPanel.add(accountsTitle, BorderLayout.NORTH);

        contentPanel.add(accountsPanel, "Accounts");
        accountsButton.addActionListener(e ->cardLayout.show(contentPanel, "Accounts"));

        JPanel transactionsPanel = new JPanel(new BorderLayout());
        stylePanel(transactionsPanel);
        JLabel transactionsTitle = new JLabel("Transactions");
        transactionsTitle.setFont(new Font("SansSerif", Font.BOLD, 26));

        transactionsPanel.add(transactionsTitle, BorderLayout.NORTH);

        contentPanel.add(transactionsPanel, "Transactions");
        transactionsButton.addActionListener(e ->cardLayout.show(contentPanel, "Transactions"));
        
        JPanel categoriesPanel = new JPanel(new BorderLayout());
        stylePanel(categoriesPanel);

        JLabel categoriesTitle = new JLabel("Categories");
        categoriesTitle.setFont(new Font("SansSerif", Font.BOLD, 26));

        categoriesPanel.add(categoriesTitle, BorderLayout.NORTH);

        contentPanel.add(categoriesPanel, "Categories");
        categoriesButton.addActionListener(e ->cardLayout.show(contentPanel, "Categories"));
        
        JPanel recurringPanel = new JPanel(new BorderLayout());
        stylePanel(recurringPanel);

        JLabel recurringTitle = new JLabel("Recurring Payments");
        recurringTitle.setFont(new Font("SansSerif", Font.BOLD, 26));

        recurringPanel.add(recurringTitle, BorderLayout.NORTH);

        contentPanel.add(recurringPanel, "Recurring");
        recurringButton.addActionListener(e ->cardLayout.show(contentPanel, "Recurring Payments"));
        

        contentPanel.add(accountsPanel, "Accounts");
        accountsButton.addActionListener(e ->cardLayout.show(contentPanel, "Accounts"));
        
        JPanel reportsPanel = new JPanel(new BorderLayout());
        stylePanel(reportsPanel);

        JLabel reportsTitle = new JLabel("Reports");
        reportsTitle.setFont(new Font("SansSerif", Font.BOLD, 26));

        reportsPanel.add(reportsTitle, BorderLayout.NORTH);

        contentPanel.add(reportsPanel, "Reports");
        reportsButton.addActionListener(e ->cardLayout.show(contentPanel, "Reports"));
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