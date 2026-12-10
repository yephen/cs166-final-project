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

public class CategoriesPanel extends BaseTablePanel {

    private final CategoryDAO dao = new CategoryDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private DefaultPieDataset<String> categoryDataset;

    public CategoriesPanel() {

    super(
        "Categories",
        new String[]{"Category"}
    );

    add(createCategoryChart(), BorderLayout.EAST);
}

    public void refreshData(int userId) {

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

    PiePlot<?> plot = (PiePlot<?>) chart.getPlot();

    plot.setBackgroundPaint(Color.WHITE);
    plot.setOutlineVisible(false);
    plot.setShadowPaint(null);
    plot.setNoDataMessage("No transactions available");

    ChartPanel chartPanel = new ChartPanel(chart);

    chartPanel.setPreferredSize(new Dimension(420, 350));
    chartPanel.setMouseWheelEnabled(false);

    return chartPanel;
}

public void refreshCategoryChart(int userId) {

    categoryDataset.clear();

    try {
        Map<String, BigDecimal> totals =
            dashboardDAO.getCategoryTotals(userId);

        for (Map.Entry<String, BigDecimal> entry
                : totals.entrySet()) {

            categoryDataset.setValue(
                entry.getKey(),
                entry.getValue()
            );
        }

    } catch (SQLException e) {
        showError(
            "Unable to load category totals: "
            + e.getMessage()
        );
    }
}
}