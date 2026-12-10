package gui;

import javax.swing.*;
import java.awt.*;
import db.DashboardDAO;
import java.sql.SQLException;
import java.math.BigDecimal;

public class DashboardPanel extends JPanel {

    public DashboardPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 246, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));

        DashboardDAO dao = new DashboardDAO();
        int userId = 1;

        add(title, BorderLayout.NORTH);
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        summaryPanel.setOpaque(false);

        try {
            BigDecimal balance = dao.getTotalBalance(userId);

            summaryPanel.add(createSummaryCard(
            "Total Balance",
            String.format("$%,.2f", balance)
         ));

            } catch (SQLException e) {
            JOptionPane.showMessageDialog(
            this,
            "Unable to load dashboard data: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
        }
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