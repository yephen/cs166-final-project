package db;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class CategoryDAO {

    public List<Object[]> getCategories(int userId)
        throws SQLException {

    List<Object[]> categories = new ArrayList<>();

    String sql = """
        SELECT DISTINCT categoryType
        FROM Transactions
        WHERE userID = ?
        ORDER BY categoryType
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, userId);

        try (ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categories.add(new Object[]{
                    rs.getString("categoryType")
                });
            }
        }
    }

    return categories;
}
}