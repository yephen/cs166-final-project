package gui;

import db.RecurringPaymentDAO;
import java.sql.SQLException;

public class RecurringPaymentsPanel extends BaseTablePanel {

    private final RecurringPaymentDAO dao = new RecurringPaymentDAO();

    public RecurringPaymentsPanel() {
        super(
            "Recurring Payments",
            new String[]{
                "Payment ID",
                "Account ID",
                "Category",
                "Number of Times",
                "Amount"
            }
        );
    }

    public void refreshData(int userId) {
        tableModel.setRowCount(0);

        try {
            loadRows(dao.getRecurringPayments(userId));

        } catch (SQLException e) {
            showError(
                "Unable to load recurring payments: " + e.getMessage()
            );
        }
    }
}