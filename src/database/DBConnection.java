package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String URL = "jdbc:sqlite:restaurant.db";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found", e);
        }
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        String createMenu = "CREATE TABLE IF NOT EXISTS Menu (id INTEGER PRIMARY KEY AUTOINCREMENT, itemName TEXT NOT NULL, category TEXT NOT NULL, price REAL NOT NULL)";
        String createBills = "CREATE TABLE IF NOT EXISTS Bills (billId INTEGER PRIMARY KEY AUTOINCREMENT, customerName TEXT NOT NULL, date TEXT NOT NULL, subtotal REAL NOT NULL, gst REAL NOT NULL, discount REAL NOT NULL, grandTotal REAL NOT NULL)";
        String createBillItems = "CREATE TABLE IF NOT EXISTS BillItems (id INTEGER PRIMARY KEY AUTOINCREMENT, billId INTEGER NOT NULL, itemName TEXT NOT NULL, quantity INTEGER NOT NULL, price REAL NOT NULL)";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createMenu);
            stmt.execute(createBills);
            stmt.execute(createBillItems);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
