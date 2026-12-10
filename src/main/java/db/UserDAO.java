package db;

import models.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class UserDAO {

    public List<User> getAllUsers() throws SQLException {

        String sql = "SELECT id, fname, lname FROM Users ORDER BY id";

        List<User> users = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                users.add(new User(
                    rs.getInt("id"),
                    rs.getString("fname"),
                    rs.getString("lname")
                ));
            }
        }

        return users;
    }
}