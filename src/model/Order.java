package model;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private final List<OrderItem> items = new ArrayList<>();

    public void addItem(OrderItem item) {
        for (OrderItem existing : items) {
            if (existing.getFoodItem().getId() == item.getFoodItem().getId()) {
                existing.setQuantity(existing.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public void removeItem(int foodId) {
        items.removeIf(item -> item.getFoodItem().getId() == foodId);
    }

    public void clear() {
        items.clear();
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
