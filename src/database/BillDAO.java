package database;

import model.Bill;
import model.FoodItem;
import model.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {
    public int saveBill(Bill bill) {
        String billSql = "INSERT INTO Bills (customerName, paymentMethod, subtotal, gst, discount, grandTotal, date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO BillItems (billId, itemName, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement billStmt = conn.prepareStatement(billSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                billStmt.setString(1, bill.getCustomerName());
                billStmt.setString(2, bill.getPaymentMethod());
                billStmt.setDouble(3, bill.getSubtotal());
                billStmt.setDouble(4, bill.getGst());
                billStmt.setDouble(5, bill.getDiscount());
                billStmt.setDouble(6, bill.getGrandTotal());
                billStmt.setString(7, bill.getDate());
                billStmt.executeUpdate();
                try (ResultSet keys = billStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        int billId = keys.getInt(1);
                        try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                            for (OrderItem item : bill.getItems()) {
                                itemStmt.setInt(1, billId);
                                itemStmt.setString(2, item.getFoodItem().getItemName());
                                itemStmt.setInt(3, item.getQuantity());
                                itemStmt.setDouble(4, item.getFoodItem().getPrice());
                                itemStmt.addBatch();
                            }
                            itemStmt.executeBatch();
                        }
                        conn.commit();
                        return billId;
                    }
                }
            }
            conn.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Bill> getAllBills() {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT billId, customerName, paymentMethod, subtotal, gst, discount, grandTotal, date FROM Bills ORDER BY billId DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                bills.add(new Bill(rs.getInt("billId"), rs.getString("customerName"), rs.getString("paymentMethod"), rs.getDouble("subtotal"), rs.getDouble("gst"), rs.getDouble("discount"), rs.getDouble("grandTotal"), rs.getString("date"), new ArrayList<>()));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }

    public boolean deleteBill(int billId) {
        String deleteItemsSql = "DELETE FROM BillItems WHERE billId = ?";
        String deleteBillSql = "DELETE FROM Bills WHERE billId = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement itemStmt = conn.prepareStatement(deleteItemsSql)) {
                itemStmt.setInt(1, billId);
                itemStmt.executeUpdate();
            }
            try (PreparedStatement billStmt = conn.prepareStatement(deleteBillSql)) {
                billStmt.setInt(1, billId);
                billStmt.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<OrderItem> getBillItems(int billId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT itemName, quantity, price FROM BillItems WHERE billId = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, billId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                FoodItem temp = new FoodItem();
                temp.setItemName(rs.getString("itemName"));
                temp.setPrice(rs.getDouble("price"));
                items.add(new OrderItem(temp, rs.getInt("quantity")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public double getTodaySales() {
        String sql = "SELECT COALESCE(SUM(grandTotal), 0) FROM Bills WHERE date LIKE ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy")) + "%");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getBillCount() {
        String sql = "SELECT COUNT(*) FROM Bills";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
