package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Bill {
    private int billId;
    private String customerName;
    private String paymentMethod;
    private double subtotal;
    private double gst;
    private double discount;
    private double grandTotal;
    private String date;
    private List<OrderItem> items;

    public Bill(int billId, String customerName, String paymentMethod, double subtotal, double gst, double discount, double grandTotal, String date, List<OrderItem> items) {
        this.billId = billId;
        this.customerName = customerName;
        this.paymentMethod = paymentMethod;
        this.subtotal = subtotal;
        this.gst = gst;
        this.discount = discount;
        this.grandTotal = grandTotal;
        this.date = date;
        this.items = items;
    }

    public Bill(int billId, String customerName, String date, double subtotal, double gst, double discount, double grandTotal, List<OrderItem> items) {
        this(billId, customerName, "Cash", subtotal, gst, discount, grandTotal, date, items);
    }

    public static Bill createBill(String customerName, String paymentMethod, List<OrderItem> items, double discount) {
        double subtotal = items.stream().mapToDouble(OrderItem::getLineTotal).sum();
        double gst = subtotal * 0.18;
        double discounted = subtotal * (discount / 100.0);
        double grandTotal = subtotal + gst - discounted;
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        return new Bill(0, customerName, paymentMethod, subtotal, gst, discounted, grandTotal, date, items);
    }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }
    public String getCustomerName() { return customerName; }
    public String getPaymentMethod() { return paymentMethod; }
    public double getSubtotal() { return subtotal; }
    public double getGst() { return gst; }
    public double getDiscount() { return discount; }
    public double getGrandTotal() { return grandTotal; }
    public String getDate() { return date; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
