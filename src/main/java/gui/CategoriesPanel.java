package gui;

import db.CategoryDAO;
import java.sql.SQLException;
import db.DashboardDAO;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.table.DefaultTableCellRenderer;

import org.jfree.chart.ChartMouseEvent;
import org.jfree.chart.ChartMouseListener;
import org.jfree.chart.entity.PieSectionEntity;

public class CategoriesPanel extends BaseTablePanel {

    private final CategoryDAO dao = new CategoryDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private DefaultPieDataset<String> categoryDataset;
    private PiePlot<?> categoryPlot;
private String highlightedCategory;

private final Map<String, Paint> originalColors =
    new java.util.HashMap<>();

    public CategoriesPanel() {

    super(
        "Categories",
        new String[]{"Category"}
    );

    add(createCategoryChart(), BorderLayout.EAST);
    setupTableHighlighting();
}

    public void refreshData(int userId) {

    highlightCategory(null);

    tableModel.setRowCount(0);

    try {
        loadRows(dao.getCategories(userId));

    } catch (SQLException e) {
        showError(
            "Unable to load categories: "
            + e.getMessage()
        );
    }

    refreshCategoryChart(userId);
}
    private ChartPanel createCategoryChart() {

    categoryDataset = new DefaultPieDataset<>();

    JFreeChart chart = ChartFactory.createPieChart(
        "Transaction Amount by Category",
        categoryDataset,
        true,
        true,
        false
    );

    chart.setBackgroundPaint(Color.WHITE);

    categoryPlot = (PiePlot<?>) chart.getPlot();

    categoryPlot.setBackgroundPaint(Color.WHITE);
    categoryPlot.setOutlineVisible(false);
    categoryPlot.setShadowPaint(null);
    categoryPlot.setNoDataMessage("No transactions available");

    ChartPanel chartPanel = new ChartPanel(chart);

    chartPanel.setPreferredSize(new Dimension(420, 350));
chartPanel.setMouseWheelEnabled(false);

setupChartHighlighting(chartPanel);

return chartPanel;
}

public void refreshCategoryChart(int userId) {

    categoryDataset.clear();

    originalColors.clear();

Color[] palette = {
    new Color(52, 152, 219),
    new Color(46, 204, 113),
    new Color(241, 196, 15),
    new Color(155, 89, 182),
    new Color(230, 126, 34),
    new Color(231, 76, 60),
    new Color(26, 188, 156),
    new Color(52, 73, 94),
    new Color(149, 165, 166),
    new Color(192, 57, 43),
    new Color(41, 128, 185),
    new Color(39, 174, 96),
    new Color(142, 68, 173),
    new Color(211, 84, 0),
    new Color(127, 140, 141)
};

int colorIndex = 0;

    try {
        Map<String, BigDecimal> totals =
            dashboardDAO.getCategoryTotals(userId);

        for (Map.Entry<String, BigDecimal> entry
                : totals.entrySet()) {

            categoryDataset.setValue(
                entry.getKey(),
                entry.getValue()
            );
            Color color = palette[colorIndex % palette.length];

originalColors.put(entry.getKey(), color);

categoryPlot.setSectionPaint(entry.getKey(), color);

colorIndex++;
        }

    } catch (SQLException e) {
        showError(
            "Unable to load category totals: "
            + e.getMessage()
        );
    }
}

private void setupTableHighlighting() {
    table.setDefaultRenderer(
    Object.class,
    new DefaultTableCellRenderer() {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            Component component =
                super.getTableCellRendererComponent(
                    table, value, isSelected,
                    hasFocus, row, column
                );

            if (value != null &&
                value.toString().equals(highlightedCategory)) {

                component.setBackground(
                    new Color(210, 230, 250)
                );
                component.setForeground(Color.BLACK);

            } else if (isSelected) {

                component.setBackground(
                    table.getSelectionBackground()
                );
                component.setForeground(
                    table.getSelectionForeground()
                );

            } else {

                component.setBackground(table.getBackground());
                component.setForeground(table.getForeground());
            }

            return component;
        }
    }
);

    table.addMouseMotionListener(new MouseMotionAdapter() {

        @Override
        public void mouseMoved(MouseEvent e) {

            int row = table.rowAtPoint(e.getPoint());

            if (row >= 0) {

                int modelRow = table.convertRowIndexToModel(row);

                String category = tableModel
                    .getValueAt(modelRow, 0)
                    .toString();

                highlightCategory(category);

            } else {
                highlightCategory(null);
            }
        }
    });

    table.addMouseListener(new MouseAdapter() {

        @Override
        public void mouseExited(MouseEvent e) {
            highlightCategory(null);
        }
    });
}

private void setupChartHighlighting(ChartPanel chartPanel) {

    chartPanel.addChartMouseListener(new ChartMouseListener() {

        @Override
        public void chartMouseClicked(ChartMouseEvent event) {
        }

        @Override
        public void chartMouseMoved(ChartMouseEvent event) {

            if (event.getEntity() instanceof PieSectionEntity section) {

                highlightCategory(
                    section.getSectionKey().toString()
                );

            } else {
                highlightCategory(null);
            }
        }
    });

    chartPanel.addMouseListener(new MouseAdapter() {

        @Override
        public void mouseExited(MouseEvent e) {
            highlightCategory(null);
        }
    });
}

private void highlightCategory(String category) {

    if (java.util.Objects.equals(highlightedCategory, category)) {
        return;
    }

    highlightedCategory = category;

    for (String key : categoryDataset.getKeys()) {

        Color color = (Color) originalColors.get(key);

        if (color == null) {
            continue;
        }

        if (category == null || key.equals(category)) {

            categoryPlot.setSectionPaint(key, color);

        } else {

            Color fadedColor = new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                60
            );

            categoryPlot.setSectionPaint(key, fadedColor);
        }
    }

    table.repaint();
}
}