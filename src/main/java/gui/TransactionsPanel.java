package gui;

import db.TransactionDAO;
import java.sql.SQLException;

public class TransactionsPanel extends BaseTablePanel {

    private final TransactionDAO dao = new TransactionDAO();

    public TransactionsPanel() {
        super(
            "Transactions",
            new String[]{
                "Transaction ID",
                "Account ID",
                "Category",
                "Amount",
                "Date"
            }
        );
    }

    public void refreshData(int userId) {
        tableModel.setRowCount(0);

        try {
            loadRows(dao.getTransactions(userId));

        } catch (SQLException e) {
            showError(
                "Unable to load transactions: " + e.getMessage()
            );
        }
    }
}