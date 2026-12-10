package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;
import java.math.BigDecimal;

public class DashboardDAO {

    public BigDecimal getTotalBalance(int userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(balance), 0) "
                   + "FROM Account WHERE ownerID = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }

        return BigDecimal.ZERO;
    }

    public int getAccountCount(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Account WHERE ownerID = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    public int getTransactionCount(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Transactions WHERE userID = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    public List<Object[]> getRecentTransactions(int userId)
        throws SQLException {

    String sql = "SELECT id, date, categoryType, amount "
               + "FROM Transactions WHERE userID = ? "
               + "ORDER BY date DESC, id DESC LIMIT 5";

    List<Object[]> transactions = new ArrayList<>();

    try (
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)
    ) {
        stmt.setInt(1, userId);

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                transactions.add(new Object[] {
                    rs.getInt("id"),
                    rs.getDate("date"),
                    rs.getString("categoryType"),
                    rs.getBigDecimal("amount")
                });
            }
        }
    }

    return transactions;
}

public Map<String, BigDecimal> getCategoryTotals(int userId)
        throws SQLException {

    Map<String, BigDecimal> totals = new LinkedHashMap<>();

    String sql = """
        SELECT categoryType, SUM(amount) AS total
        FROM Transactions
        WHERE userID = ?
        GROUP BY categoryType
        ORDER BY total DESC
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, userId);

        try (ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                totals.put(
                    rs.getString("categoryType"),
                    rs.getBigDecimal("total")
                );
            }
        }
    }

    return totals;
}
}