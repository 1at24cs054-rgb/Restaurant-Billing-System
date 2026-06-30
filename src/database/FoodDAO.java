package database;

import model.FoodItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FoodDAO {
    public void seedMenu() {
        List<FoodItem> items = List.of(
                new FoodItem(0, "Burger", "Main", 120),
                new FoodItem(0, "Pizza", "Main", 250),
                new FoodItem(0, "Coffee", "Beverage", 80),
                new FoodItem(0, "French Fries", "Side", 90),
                new FoodItem(0, "Pasta", "Main", 180),
                new FoodItem(0, "Sandwich", "Main", 110),
                new FoodItem(0, "Cold Drink", "Beverage", 60),
                new FoodItem(0, "Ice Cream", "Dessert", 70)
        );

        String checkSql = "SELECT COUNT(*) FROM Menu";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String insertSql = "INSERT INTO Menu (itemName, category, price) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            for (FoodItem item : items) {
                insertStmt.setString(1, item.getItemName());
                insertStmt.setString(2, item.getCategory());
                insertStmt.setDouble(3, item.getPrice());
                insertStmt.addBatch();
            }
            insertStmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<FoodItem> getAllMenuItems() {
        List<FoodItem> items = new ArrayList<>();
        String sql = "SELECT id, itemName, category, price FROM Menu ORDER BY id";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                items.add(new FoodItem(rs.getInt("id"), rs.getString("itemName"), rs.getString("category"), rs.getDouble("price")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
}
