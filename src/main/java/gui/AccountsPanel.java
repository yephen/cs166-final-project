package gui;

import db.AccountDAO;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

public class AccountsPanel extends BaseTablePanel {

    private final AccountDAO dao = new AccountDAO();
    private int currentUserId = -1;

    public AccountsPanel() {
        super(
            "Accounts",
            new String[]{"Account ID", "Account Type", "Balance"}
        );

        enableCrudControls();

        addButton.addActionListener(e -> showAddDialog());
        editButton.addActionListener(e -> showEditDialog());
        deleteButton.addActionListener(e -> deleteSelectedAccount());
    }

    public void refreshData(int userId) {
    currentUserId = userId;

    try {
        loadRows(dao.getAccounts(userId));

        table.clearSelection();
        table.revalidate();
        table.repaint();

    } catch (SQLException e) {
        showError("Unable to load accounts: " + e.getMessage());
    }
}

    private void showAddDialog() {

    if (currentUserId == -1) {
        showValidationError("Please select a user first.");
        return;
    }

    JTextField idField = new JTextField();
    JTextField typeField = new JTextField();
    JTextField balanceField = new JTextField();

    JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

    form.add(new JLabel("Account ID:"));
    form.add(idField);

    form.add(new JLabel("Account Type:"));
    form.add(typeField);

    form.add(new JLabel("Initial Balance:"));
    form.add(balanceField);

    int result = JOptionPane.showConfirmDialog(
        this,
        form,
        "Add Account",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
        return;
    }

    try {
        int id = Integer.parseInt(idField.getText().trim());
        String type = typeField.getText().trim();

        BigDecimal balance = new BigDecimal(
            balanceField.getText().trim()
        );

        if (!validateAccountInput(type, balance)) {
            return;
        }

        int affectedRows = dao.addAccount(
            id, type, balance, currentUserId
        );

        if (affectedRows == 1) {
            refreshData(currentUserId);
            showSuccess("Account added successfully.");
        } else {
            showError("Unable to add account.");
        }

    } catch (NumberFormatException e) {
        showValidationError(
            "Account ID and balance must be valid numbers."
        );

    } catch (SQLException e) {
        if ("23505".equals(e.getSQLState())) {
            showValidationError("This account ID already exists.");
        } else {
            showError("Unable to add account: " + e.getMessage());
        }
    }
}
private boolean validateAccountInput(
        String type, BigDecimal balance) {

    if (type.isBlank()) {
        showValidationError("Account type cannot be empty.");
        return false;
    }

    if (type.length() > 30) {
        showValidationError(
            "Account type cannot exceed 30 characters."
        );
        return false;
    }

    if (balance.scale() > 2 ||
        balance.abs().compareTo(
            new BigDecimal("10000000000")
        ) >= 0) {

        showValidationError(
            "Enter a valid balance with up to two decimal places."
        );
        return false;
    }

    return true;
}

private void showEditDialog() {

    int selectedRow = table.getSelectedRow();

    if (selectedRow == -1) {
        showValidationError("Please select an account.");
        return;
    }

    int modelRow = table.convertRowIndexToModel(selectedRow);

    int accountId = ((Number)
        tableModel.getValueAt(modelRow, 0)).intValue();

    JTextField typeField = new JTextField(
        tableModel.getValueAt(modelRow, 1).toString()
    );

    JTextField balanceField = new JTextField(
        tableModel.getValueAt(modelRow, 2).toString()
    );

    JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

    form.add(new JLabel("Account ID:"));
    form.add(new JLabel(String.valueOf(accountId)));

    form.add(new JLabel("Account Type:"));
    form.add(typeField);

    form.add(new JLabel("Balance:"));
    form.add(balanceField);

    int result = JOptionPane.showConfirmDialog(
        this,
        form,
        "Edit Account",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
        return;
    }

    try {
        String type = typeField.getText().trim();

        BigDecimal balance = new BigDecimal(
            balanceField.getText().trim()
        );

        if (!validateAccountInput(type, balance)) {
            return;
        }

        int affectedRows = dao.updateAccount(
            accountId, type, balance, currentUserId
        );

        if (affectedRows == 1) {
            refreshData(currentUserId);
            showSuccess("Account updated successfully.");
        } else {
            showError("Account could not be updated.");
        }

    } catch (NumberFormatException e) {
        showValidationError("Balance must be a valid number.");

    } catch (SQLException e) {
        showError("Unable to update account: " + e.getMessage());
    }
}
private void deleteSelectedAccount() {

    int selectedRow = table.getSelectedRow();

    if (selectedRow == -1) {
        showValidationError("Please select an account.");
        return;
    }

    int modelRow = table.convertRowIndexToModel(selectedRow);

    int accountId = ((Number)
        tableModel.getValueAt(modelRow, 0)).intValue();

    if (!confirmDelete(
        "Are you sure you want to delete account "
        + accountId + "?"
    )) {
        return;
    }

    try {
        int affectedRows = dao.deleteAccount(
            accountId, currentUserId
        );

        if (affectedRows == 1) {
            refreshData(currentUserId);
            showSuccess("Account deleted successfully.");
        } else {
            showError("Account could not be deleted.");
        }

    } catch (SQLException e) {
        if ("23503".equals(e.getSQLState())) {
            showValidationError(
                "Cannot delete this account because it has "
                + "associated transactions or recurring payments."
            );
        } else {
            showError(
                "Unable to delete account: " + e.getMessage()
            );
        }
    }
}
}