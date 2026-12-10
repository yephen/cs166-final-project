package db;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class RecurringPaymentDAO {

    public List<Object[]> getRecurringPayments(int userId)
            throws SQLException {

        String sql = "SELECT id, aid, categoryType, numberOfTimes, amount "
                   + "FROM RecurringPayment "
                   + "WHERE uid = ? "
                   + "ORDER BY id";

        List<Object[]> payments = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(new Object[]{
                        rs.getInt("id"),
                        rs.getInt("aid"),
                        rs.getString("categoryType"),
                        rs.getInt("numberOfTimes"),
                        rs.getBigDecimal("amount")
                    });
                }
            }
        }

        return payments;
    }
}