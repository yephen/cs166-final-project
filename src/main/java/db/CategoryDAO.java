package db;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class CategoryDAO {

    public List<Object[]> getCategories() throws SQLException {

        String sql = "SELECT categoryType "
                   + "FROM Category "
                   + "ORDER BY categoryType";

        List<Object[]> categories = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                categories.add(new Object[]{
                    rs.getString("categoryType")
                });
            }
        }

        return categories;
    }
}