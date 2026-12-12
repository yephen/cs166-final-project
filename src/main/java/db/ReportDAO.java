package db;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.time.YearMonth;

public class ReportDAO {

    private List<Object[]> executeReport(String sql, Object... parameters)
            throws SQLException {

        List<Object[]> results = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            for (int i = 0; i < parameters.length; i++) {
                stmt.setObject(i + 1, parameters[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {

                ResultSetMetaData metadata = rs.getMetaData();
                int columnCount = metadata.getColumnCount();

                while (rs.next()) {
                    Object[] row = new Object[columnCount];

                    for (int i = 0; i < columnCount; i++) {
                        row[i] = rs.getObject(i + 1);
                    }

                    results.add(row);
                }
            }
        }

        return results;
    }

    public List<Object[]> getLargestTransactionForMonth(
            int userId, YearMonth month)
        throws SQLException {

    String sql = """
        SELECT t.id AS transaction_id, u.fname, u.lname,
               a.id AS account_id, c.categoryType, t.amount, t.date
        FROM Transactions t
        JOIN Users u ON u.id = t.userID
        JOIN Account a ON a.id = t.accountID AND a.ownerID = t.userID
        JOIN Category c ON c.categoryType = t.categoryType
        WHERE u.id = ?
          AND t.date >= ?
          AND t.date < ?
        ORDER BY t.amount DESC, t.id
        LIMIT 1
        """;

    return executeReport(
        sql,
        userId,
        month.atDay(1),
        month.plusMonths(1).atDay(1)
    );
}

public List<Object[]> getCategorySpendingSummary(int userId)
        throws SQLException {

    String sql = """
        SELECT c.categoryType, COUNT(t.id) AS transaction_count,
               SUM(t.amount) AS total_spent, AVG(t.amount) AS average_amount
        FROM Category c
        JOIN Transactions t ON t.categoryType = c.categoryType
        WHERE t.userID = ?
        GROUP BY c.categoryType
        ORDER BY total_spent DESC, c.categoryType
        """;

    return executeReport(sql, userId);
}

public List<Object[]> getMostFrequentCategory(int userId)
        throws SQLException {

    String sql = """
        WITH category_counts AS (
            SELECT t.categoryType, COUNT(*) AS transaction_count
            FROM Transactions t
            WHERE t.userID = ?
            GROUP BY t.categoryType
        )
        SELECT categoryType, transaction_count
        FROM category_counts
        WHERE transaction_count = (
            SELECT MAX(transaction_count)
            FROM category_counts
        )
        ORDER BY categoryType
        """;

    return executeReport(sql, userId);
}

public List<Object[]> getCategoriesUsedInEveryAccount(int userId)
        throws SQLException {

    String sql = """
        SELECT c.categoryType
        FROM Category c
        WHERE EXISTS (
            SELECT 1
            FROM Account a
            WHERE a.ownerID = ?
        )
        AND NOT EXISTS (
            SELECT 1
            FROM Account a
            WHERE a.ownerID = ?
              AND NOT EXISTS (
                  SELECT 1
                  FROM Transactions t
                  WHERE t.accountID = a.id
                    AND t.userID = a.ownerID
                    AND t.categoryType = c.categoryType
              )
        )
        ORDER BY c.categoryType
        """;

    return executeReport(sql, userId, userId);
}

public List<Object[]> getAccountTransactionRanking(int userId)
        throws SQLException {

    String sql = """
        SELECT a.id AS account_id, a.accountType,
               COUNT(t.id) AS transaction_count,
               RANK() OVER (ORDER BY COUNT(t.id) DESC) AS transaction_rank
        FROM Account a
        LEFT JOIN Transactions t
          ON t.accountID = a.id
         AND t.userID = a.ownerID
        WHERE a.ownerID = ?
        GROUP BY a.id, a.accountType
        ORDER BY transaction_rank, a.id
        """;

    return executeReport(sql, userId);
}

public List<Object[]> getHighestTotalMonth(int userId)
        throws SQLException {

    String sql = """
        SELECT DATE_TRUNC('month', date)::date AS month,
               SUM(amount) AS total
        FROM Transactions
        WHERE userID = ?
        GROUP BY DATE_TRUNC('month', date)
        ORDER BY total DESC, month
        LIMIT 1
        """;

    return executeReport(sql, userId);
}

}