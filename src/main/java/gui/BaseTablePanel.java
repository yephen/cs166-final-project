package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BaseTablePanel extends JPanel {

    protected DefaultTableModel tableModel;
    protected JTable table;
    protected JButton addButton;
    protected JButton editButton;
    protected JButton deleteButton;

    public BaseTablePanel(String title, String[] columns) {

    setLayout(new BorderLayout(0, 20));
    setBackground(new Color(245, 246, 248));

    setBorder(
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    );

    // Page title
    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));

    add(titleLabel, BorderLayout.NORTH);

    // Initialize table model
    tableModel = new DefaultTableModel(columns, 0);

    // Initialize table
    table = new JTable(tableModel);
    table.setRowHeight(30);
    table.setDefaultEditor(Object.class, null);
    table.setFillsViewportHeight(false);
    table.getTableHeader().setReorderingAllowed(false);

    table.setSelectionMode(
    ListSelectionModel.SINGLE_SELECTION
    );
    // Add scrollable table
    JScrollPane scrollPane = new JScrollPane(table);

table.setPreferredScrollableViewportSize(
    new Dimension(0, 0)
);

JPanel tableContainer = new JPanel(new BorderLayout());
tableContainer.setOpaque(false);

tableContainer.add(scrollPane, BorderLayout.NORTH);

add(tableContainer, BorderLayout.CENTER);
}

protected void enableCrudControls() {

    // Initialize CRUD buttons
    addButton = new JButton("Add");
    editButton = new JButton("Edit");
    deleteButton = new JButton("Delete");

    // Create toolbar
    JPanel toolbar = new JPanel(
        new FlowLayout(FlowLayout.LEFT, 10, 0)
    );

    toolbar.setOpaque(false);

    // Set button sizes
    addButton.setPreferredSize(new Dimension(100, 35));
    editButton.setPreferredSize(new Dimension(100, 35));
    deleteButton.setPreferredSize(new Dimension(100, 35));

    // Disable Edit and Delete until a row is selected
    editButton.setEnabled(false);
    deleteButton.setEnabled(false);

    // Add buttons to toolbar
    toolbar.add(addButton);
    toolbar.add(editButton);
    toolbar.add(deleteButton);

    // Update button availability based on row selection
    table.getSelectionModel().addListSelectionListener(e -> {

        boolean hasSelection = table.getSelectedRow() != -1;

        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
    });

    // Add toolbar to the bottom of the page
    add(toolbar, BorderLayout.SOUTH);
}

    protected void loadRows(List<Object[]> rows) {

    tableModel.setRowCount(0);

    for (Object[] row : rows) {
        tableModel.addRow(row);
    }

    int tableHeight = table.getRowCount() * table.getRowHeight();

    table.setPreferredScrollableViewportSize(
        new Dimension(0, Math.min(tableHeight, 360))
    );

    revalidate();
    repaint();
}

    protected void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    protected void showValidationError(String message) {
    JOptionPane.showMessageDialog(
        this,
        message,
        "Invalid Input",
        JOptionPane.WARNING_MESSAGE
    );
}

protected boolean confirmDelete(String message) {

    int result = JOptionPane.showConfirmDialog(
        this,
        message,
        "Confirm Deletion",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
    );

    return result == JOptionPane.YES_OPTION;
}

protected void showSuccess(String message) {
    JOptionPane.showMessageDialog(
        this,
        message,
        "Success",
        JOptionPane.INFORMATION_MESSAGE
    );
}
}   