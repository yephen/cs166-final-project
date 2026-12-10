package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BaseTablePanel extends JPanel {

    protected DefaultTableModel tableModel;
    protected JTable table;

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
}