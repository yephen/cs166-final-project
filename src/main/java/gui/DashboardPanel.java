package gui;

import javax.swing.*;
import java.awt.*;
import db.DashboardDAO;
import java.sql.SQLException;
import java.math.BigDecimal;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {
    private final DashboardDAO dao = new DashboardDAO();
    private JPanel summaryPanel;
    private DefaultTableModel tableModel;
    private JTable transactionTable;


    public DashboardPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 246, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));

        add(title, BorderLayout.NORTH);
        summaryPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        summaryPanel.setOpaque(false);

        JPanel bodyPanel = new JPanel(new BorderLayout(0, 20));
        bodyPanel.setOpaque(false);

        bodyPanel.add(summaryPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Date", "Category", "Amount"};

        tableModel = new DefaultTableModel(columns, 0);

        transactionTable = new JTable(tableModel);
        transactionTable.setDefaultEditor(Object.class, null);
        transactionTable.getTableHeader().setReorderingAllowed(false);
        transactionTable.setRowHeight(30);
        transactionTable.setFillsViewportHeight(false);

        transactionTable.setPreferredScrollableViewportSize(
        new Dimension(
            0,
            transactionTable.getRowCount() * transactionTable.getRowHeight()
        )
    );

JScrollPane scrollPane = new JScrollPane(transactionTable);
        JPanel recentPanel = new JPanel(new BorderLayout(0, 10));
        recentPanel.setOpaque(false);

        JLabel recentTitle = new JLabel("Recent Transactions");
        recentTitle.setFont(new Font("SansSerif", Font.BOLD, 20));

        recentPanel.add(recentTitle, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setOpaque(false);
        tableContainer.add(scrollPane, BorderLayout.NORTH);

        recentPanel.add(tableContainer, BorderLayout.CENTER);

        bodyPanel.add(recentPanel, BorderLayout.CENTER);

        add(bodyPanel, BorderLayout.CENTER);
    }

    public void refreshData(int userId) {

    // Clear previous user's data
    summaryPanel.removeAll();
    tableModel.setRowCount(0);

    // Load summary cards
    try {
        BigDecimal balance = dao.getTotalBalance(userId);

        summaryPanel.add(createSummaryCard(
            "Total Balance",
            String.format("$%,.2f", balance)
        ));

        summaryPanel.add(createSummaryCard(
            "Accounts",
            String.valueOf(dao.getAccountCount(userId))
        ));

        summaryPanel.add(createSummaryCard(
            "Transactions",
            String.valueOf(dao.getTransactionCount(userId))
        ));

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Unable to load dashboard data: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // Load recent transactions
    try {
        for (Object[] transaction : dao.getRecentTransactions(userId)) {
            tableModel.addRow(transaction);
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Unable to load transactions: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // Adjust table height based on the number of rows
    transactionTable.setPreferredScrollableViewportSize(
        new Dimension(
            0,
            transactionTable.getRowCount() * transactionTable.getRowHeight()
        )
    );

    // Refresh the GUI
    revalidate();
    repaint();
}

    private JPanel createSummaryCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout(0, 10));

        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 231)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(new Color(32, 53, 77));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }
}