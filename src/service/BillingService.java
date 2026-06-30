package service;

import database.FoodDAO;
import database.OrderDAO;
import model.Bill;
import model.FoodItem;
import model.Order;
import model.OrderItem;

import java.util.List;

public class BillingService {
    private final FoodDAO foodDAO = new FoodDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    public List<FoodItem> getMenuItems() {
        return foodDAO.getAllMenuItems();
    }

    public void initializeMenu() {
        foodDAO.seedMenu();
    }

    public Order createOrder() {
        return new Order();
    }

    public void addToOrder(Order order, FoodItem foodItem) {
        order.addItem(new OrderItem(foodItem, 1));
    }

    public void increaseQuantity(Order order, FoodItem foodItem) {
        for (OrderItem item : order.getItems()) {
            if (item.getFoodItem().getId() == foodItem.getId()) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        order.addItem(new OrderItem(foodItem, 1));
    }

    public void decreaseQuantity(Order order, FoodItem foodItem) {
        for (OrderItem item : order.getItems()) {
            if (item.getFoodItem().getId() == foodItem.getId()) {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    order.removeItem(foodItem.getId());
                }
                return;
            }
        }
    }

    public Bill generateBill(String customerName, Order order, double discount) {
        return generateBill(customerName, order, discount, "Cash");
    }

    public Bill generateBill(String customerName, Order order, double discount, String paymentMethod) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (order == null || order.isEmpty()) {
            throw new IllegalArgumentException("Cart cannot be empty.");
        }
        Bill bill = Bill.createBill(customerName, paymentMethod, order.getItems(), discount);
        int billId = orderDAO.saveBill(bill);
        bill.setBillId(billId);
        return bill;
    }

    public List<Bill> getBills() {
        return orderDAO.getAllBills();
    }

    public List<OrderItem> getBillItems(int billId) {
        return orderDAO.getBillItems(billId);
    }

    public boolean deleteBill(int billId) {
        return orderDAO.deleteBill(billId);
    }

    public double getTodaySales() {
        return orderDAO.getTodaySales();
    }

    public int getBillCount() {
        return orderDAO.getBillCount();
    }
}
