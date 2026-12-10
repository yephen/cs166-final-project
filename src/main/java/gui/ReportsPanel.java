package gui;

import db.ReportDAO;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ReportsPanel extends BaseTablePanel {

    private final ReportDAO dao = new ReportDAO();
    private JComboBox<String> reportComboBox;
    private int currentUserId = -1;

    public ReportsPanel() {
        super("Reports", new String[]{"Results"});

        String[] reports = {
            "Largest Transaction by Month",
            "Highest Total Category",
            "Most Frequent Category",
            "User Accounts",
            "Most Active Account",
            "Highest Total Month"
        };

        reportComboBox = new JComboBox<>(reports);

        JButton runButton = new JButton("Run Report");

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        controls.setOpaque(false);
        controls.add(new JLabel("Select Report:"));
        controls.add(reportComboBox);
        controls.add(runButton);

        add(controls, BorderLayout.SOUTH);

        runButton.addActionListener(e -> runReport());
    }

    public void refreshData(int userId) {
        currentUserId = userId;
        tableModel.setRowCount(0);
    }

    private void runReport() {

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

        switch (reportComboBox.getSelectedIndex()) {

            case 0:
                columns = new String[]{
                    "Month",
                    "Largest Transaction"
                };

                rows = dao.getLargestTransactionByMonth(currentUserId);
                break;

            case 1:
                columns = new String[]{
                    "Category",
                    "Total Amount"
                };

                rows = dao.getHighestTotalCategory(currentUserId);
                break;

            case 2:
                columns = new String[]{
                    "Category",
                    "Transaction Count"
                };

                rows = dao.getMostFrequentCategory(currentUserId);
                break;

            case 3:
                columns = new String[]{
                    "First Name",
                    "Last Name",
                    "Account ID",
                    "Account Type",
                    "Balance"
                };

                rows = dao.getUserAccounts(currentUserId);
                break;

            case 4:
                columns = new String[]{
                    "Account ID",
                    "Account Type",
                    "Transaction Count"
                };

                rows = dao.getMostActiveAccount(currentUserId);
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