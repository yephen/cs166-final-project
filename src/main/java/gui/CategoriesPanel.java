package gui;

import db.CategoryDAO;
import java.sql.SQLException;

public class CategoriesPanel extends BaseTablePanel {

    private final CategoryDAO dao = new CategoryDAO();

    public CategoriesPanel() {
        super("Categories", new String[]{"Category"});
    }

    public void refreshData() {
        tableModel.setRowCount(0);

        try {
            loadRows(dao.getCategories());

        } catch (SQLException e) {
            showError(
                "Unable to load categories: " + e.getMessage()
            );
        }
    }
}