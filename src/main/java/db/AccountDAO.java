package db;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;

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

    public int addAccount(
        int id,
        String type,
        BigDecimal balance,
        int userId) throws SQLException {

    String sql = """
        INSERT INTO Account (id, accountType, balance, ownerID)
        VALUES (?, ?, ?, ?)
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, id);
        stmt.setString(2, type);
        stmt.setBigDecimal(3, balance);
        stmt.setInt(4, userId);

        return stmt.executeUpdate();
    }
}

public int updateAccount(
        int id,
        String type,
        BigDecimal balance,
        int userId) throws SQLException {

    String sql = """
        UPDATE Account
        SET accountType = ?, balance = ?
        WHERE id = ? AND ownerID = ?
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, type);
        stmt.setBigDecimal(2, balance);
        stmt.setInt(3, id);
        stmt.setInt(4, userId);

        return stmt.executeUpdate();
    }
}

public int deleteAccount(int id, int userId)
        throws SQLException {

    String sql = """
        DELETE FROM Account
        WHERE id = ? AND ownerID = ?
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, id);
        stmt.setInt(2, userId);

        return stmt.executeUpdate();
    }
}
}