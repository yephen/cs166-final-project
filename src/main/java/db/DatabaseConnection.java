package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault(
            "DB_URL",
            "jdbc:postgresql://localhost:5432/personal_finance_db"
        );
        String username = System.getenv().getOrDefault("DB_USER", "cs166_user");
        String password = System.getenv("DB_PASSWORD");

        return DriverManager.getConnection(url, username, password);
    }
}