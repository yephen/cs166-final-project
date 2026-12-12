package gui;

import db.ReportDAO;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ReportsPanel extends BaseTablePanel {

    private final ReportDAO dao = new ReportDAO();
    private JComboBox<String> reportComboBox;
    private int currentUserId = -1;

    public ReportsPanel() {
        super("Reports", new String[]{"Results"});

        String[] reports = {
            "Largest Transaction in Month",
            "Spending by Category",
            "Most Frequent Category",
            "Categories Used in Every Account",
            "Account Transaction Ranking",
            "Highest Total Month"
        };

        reportComboBox = new JComboBox<>(reports);
        JLabel monthLabel = new JLabel("Month (YYYY-MM):");
        JTextField monthField = new JTextField("2026-11", 7);

        JButton runButton = new JButton("Run Report");

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        controls.setOpaque(false);
        controls.add(new JLabel("Select Report:"));
        controls.add(reportComboBox);
        controls.add(monthLabel);
        controls.add(monthField);
        controls.add(runButton);

        add(controls, BorderLayout.SOUTH);

        Runnable updateMonthControls = () -> {
            boolean monthReportSelected = reportComboBox.getSelectedIndex() == 0;
            monthLabel.setVisible(monthReportSelected);
            monthField.setVisible(monthReportSelected);
            controls.revalidate();
        };
        reportComboBox.addActionListener(e -> updateMonthControls.run());
        updateMonthControls.run();

        runButton.addActionListener(e -> runReport(monthField.getText()));
    }

    public void refreshData(int userId) {
        currentUserId = userId;
        tableModel.setRowCount(0);
    }

    private void runReport(String monthText) {

    if (currentUserId == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Please select a user first."
        );
        return;
    }

    loadRows(java.util.Collections.emptyList());

    try {
        List<Object[]> rows;
        String[] columns;
        int reportIndex = reportComboBox.getSelectedIndex();
        YearMonth reportMonth = null;
        if (reportIndex == 0) {
            try {
                reportMonth = YearMonth.parse(monthText.trim());
            } catch (DateTimeParseException e) {
                showValidationError("Enter the month in YYYY-MM format.");
                return;
            }
        }

        switch (reportIndex) {

            case 0:
                columns = new String[]{
                    "Transaction ID",
                    "First Name",
                    "Last Name",
                    "Account ID",
                    "Category",
                    "Amount",
                    "Date"
                };

                rows = dao.getLargestTransactionForMonth(currentUserId, reportMonth);
                break;

            case 1:
                columns = new String[]{
                    "Category",
                    "Transaction Count",
                    "Total Amount",
                    "Average Amount"
                };

                rows = dao.getCategorySpendingSummary(currentUserId);
                break;

            case 2:
                columns = new String[]{
                    "Category",
                    "Transaction Count"
                };

                rows = dao.getMostFrequentCategory(currentUserId);
                break;

            case 3:
                columns = new String[]{"Category"};

                rows = dao.getCategoriesUsedInEveryAccount(currentUserId);
                break;

            case 4:
                columns = new String[]{
                    "Account ID",
                    "Account Type",
                    "Transaction Count",
                    "Rank"
                };

                rows = dao.getAccountTransactionRanking(currentUserId);
                break;

            case 5:
                columns = new String[]{
                    "Month",
                    "Total Amount"
                };

                rows = dao.getHighestTotalMonth(currentUserId);
                break;

            default:
                return;
        }

        // Update table columns
        tableModel.setColumnIdentifiers(columns);

        // Display report results
        loadRows(rows);

    } catch (SQLException e) {
        showError("Unable to run report: " + e.getMessage());
    }
}
}