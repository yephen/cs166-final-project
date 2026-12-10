package db;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class AccountDAO {

    public List<Object[]> getAccounts(int userId) throws SQLException {

        String sql = "SELECT id, accountType, balance "
                   + "FROM Account "
                   + "WHERE ownerID = ? "
                   + "ORDER BY id";

        List<Object[]> accounts = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("accountType"),
                        rs.getBigDecimal("balance")
                    });
                }
            }
        }

        return accounts;
    }
}