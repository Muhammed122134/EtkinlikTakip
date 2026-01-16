package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbHelper {
    private static final String URL = "jdbc:sqlserver://localhost;encrypt=true;trustServerCertificate=true;databaseName=Etkinlik";
    private static final String USER = "sa";
    private static final String PASSWORD = "1";

    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Veritabanı bağlantı hatası: " + e.getMessage());
            throw e;
        }
    }
}
