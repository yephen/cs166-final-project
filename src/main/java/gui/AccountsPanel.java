package gui;

import db.AccountDAO;
import java.sql.SQLException;

public class AccountsPanel extends BaseTablePanel {

    private final AccountDAO dao = new AccountDAO();

    public AccountsPanel() {
        super(
            "Accounts",
            new String[]{"Account ID", "Account Type", "Balance"}
        );
    }

    public void refreshData(int userId) {
        tableModel.setRowCount(0);

        try {
            loadRows(dao.getAccounts(userId));
        } catch (SQLException e) {
            showError("Unable to load accounts: " + e.getMessage());
        }
    }
}