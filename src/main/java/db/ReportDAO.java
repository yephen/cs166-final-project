package db;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class ReportDAO {

    private List<Object[]> executeReport(String sql, int userId)
            throws SQLException {

        List<Object[]> results = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, userId);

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

    public List<Object[]> getLargestTransactionByMonth(int userId)
        throws SQLException {

    String sql = """
        SELECT DATE_TRUNC('month', date)::date AS month,
               MAX(amount) AS largest_transaction
        FROM Transactions
        WHERE userID = ?
        GROUP BY DATE_TRUNC('month', date)
        ORDER BY month
        """;

    return executeReport(sql, userId);
}

public List<Object[]> getHighestTotalCategory(int userId)
        throws SQLException {

    String sql = """
        SELECT categoryType, SUM(amount) AS total
        FROM Transactions
        WHERE userID = ?
        GROUP BY categoryType
        ORDER BY total DESC, categoryType
        LIMIT 1
        """;

    return executeReport(sql, userId);
}

public List<Object[]> getMostFrequentCategory(int userId)
        throws SQLException {

    String sql = """
        SELECT categoryType, COUNT(*) AS transaction_count
        FROM Transactions
        WHERE userID = ?
        GROUP BY categoryType
        ORDER BY transaction_count DESC, categoryType
        LIMIT 1
        """;

    return executeReport(sql, userId);
}

public List<Object[]> getUserAccounts(int userId)
        throws SQLException {

    String sql = """
        SELECT U.fname, U.lname, A.id,
               A.accountType, A.balance
        FROM Users U
        JOIN Account A ON U.id = A.ownerID
        WHERE U.id = ?
        ORDER BY A.id
        """;

    return executeReport(sql, userId);
}

public List<Object[]> getMostActiveAccount(int userId)
        throws SQLException {

    String sql = """
        SELECT A.id, A.accountType,
               COUNT(T.id) AS transaction_count
        FROM Account A
        JOIN Transactions T ON A.id = T.accountID
        WHERE A.ownerID = ?
        GROUP BY A.id, A.accountType
        ORDER BY transaction_count DESC, A.id
        LIMIT 1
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