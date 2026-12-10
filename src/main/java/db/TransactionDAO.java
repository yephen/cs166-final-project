package db;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class TransactionDAO {

    public List<Object[]> getTransactions(int userId) throws SQLException {

        String sql = "SELECT id, accountID, categoryType, amount, date "
                   + "FROM Transactions "
                   + "WHERE userID = ? "
                   + "ORDER BY date DESC, id DESC";

        List<Object[]> transactions = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(new Object[]{
                        rs.getInt("id"),
                        rs.getInt("accountID"),
                        rs.getString("categoryType"),
                        rs.getBigDecimal("amount"),
                        rs.getDate("date")
                    });
                }
            }
        }

        return transactions;
    }
}