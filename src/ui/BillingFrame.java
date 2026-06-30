package ui;

import model.Bill;
import model.FoodItem;
import model.Order;
import model.OrderItem;
import service.BillingService;

import util.CurrencyUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class BillingFrame extends JFrame {
    private final BillingService billingService = new BillingService();
    private final Order order = billingService.createOrder();
    private final JLabel subtotalLabel = new JLabel(CurrencyUtil.format(0));
    private final JLabel gstLabel = new JLabel(CurrencyUtil.format(0));
    private final JLabel discountLabel = new JLabel(CurrencyUtil.format(0));
    private final JLabel totalLabel = new JLabel(CurrencyUtil.format(0));
    private final JTextArea cartArea = new JTextArea();
    private final JTextField customerField = new JTextField();
    private final JTextField discountField = new JTextField("0");
    private final Dashboard dashboard;

    public BillingFrame(Dashboard dashboard) {
        this.dashboard = dashboard;
        setTitle("New Order - Smart Restaurant Billing System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBorder(new EmptyBorder(15, 15, 15, 15));
        main.setBackground(Color.WHITE);

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(0, 2, 12, 12));
        menuPanel.setBackground(Color.WHITE);

        for (FoodItem item : billingService.getMenuItems()) {
            JPanel card = createMenuCard(item);
            menuPanel.add(card);
        }

        JScrollPane menuScroll = new JScrollPane(menuPanel);
        menuScroll.setBorder(BorderFactory.createTitledBorder("Menu Items"));

        JPanel cartPanel = new JPanel(new BorderLayout(10, 10));
        cartPanel.setBackground(Color.WHITE);
        cartPanel.setBorder(BorderFactory.createTitledBorder("Current Cart"));

        cartArea.setEditable(false);
        cartArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cartArea.setBackground(new Color(252, 252, 252));
        cartPanel.add(new JScrollPane(cartArea), BorderLayout.CENTER);

        JPanel totalsPanel = new JPanel(new GridLayout(4, 2, 4, 4));
        totalsPanel.setBackground(Color.WHITE);
        totalsPanel.add(new JLabel("Subtotal:"));
        totalsPanel.add(subtotalLabel);
        totalsPanel.add(new JLabel("GST (18%):"));
        totalsPanel.add(gstLabel);
        totalsPanel.add(new JLabel("Discount:"));
        totalsPanel.add(discountLabel);
        totalsPanel.add(new JLabel("Grand Total:"));
        totalsPanel.add(totalLabel);
        cartPanel.add(totalsPanel, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.add(new JLabel("Customer Name"));
        formPanel.add(customerField);
        formPanel.add(new JLabel("Discount %"));
        formPanel.add(discountField);
        cartPanel.add(formPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Color.WHITE);
        JButton clearBtn = new JButton("Clear Cart");
        JButton billBtn = new JButton("Generate Bill");
        clearBtn.setBackground(new Color(255, 128, 0));
        clearBtn.setForeground(Color.WHITE);
        billBtn.setBackground(new Color(255, 128, 0));
        billBtn.setForeground(Color.WHITE);
        clearBtn.addActionListener(e -> clearCart());
        billBtn.addActionListener(e -> generateBill());
        bottomPanel.add(clearBtn);
        bottomPanel.add(billBtn);
        cartPanel.add(bottomPanel, BorderLayout.PAGE_END);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, menuScroll, cartPanel);
        splitPane.setDividerLocation(600);
        main.add(splitPane, BorderLayout.CENTER);

        JButton backBtn = new JButton("Back to Dashboard");
        backBtn.addActionListener(e -> {
            dispose();
            dashboard.setVisible(true);
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Color.WHITE);
        top.add(backBtn);
        main.add(top, BorderLayout.NORTH);

        setContentPane(main);
        refreshCart();
    }

    private JPanel createMenuCard(FoodItem item) {
        JPanel card = new JPanel();
        card.setBackground(new Color(255, 245, 235));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(255, 128, 0)), new EmptyBorder(10, 10, 10, 10)));
        card.setLayout(new BorderLayout(8, 8));

        JLabel nameLabel = new JLabel(item.getItemName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel priceLabel = new JLabel(CurrencyUtil.format(item.getPrice()));
        priceLabel.setForeground(new Color(255, 128, 0));

        JButton addButton = new JButton("+");
        addButton.setBackground(new Color(255, 128, 0));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> {
            billingService.increaseQuantity(order, item);
            refreshCart();
        });

        JButton minusButton = new JButton("-");
        minusButton.setBackground(new Color(255, 128, 0));
        minusButton.setForeground(Color.WHITE);
        minusButton.addActionListener(e -> {
            billingService.decreaseQuantity(order, item);
            refreshCart();
        });

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controlPanel.setOpaque(false);
        controlPanel.add(priceLabel);
        controlPanel.add(minusButton);
        controlPanel.add(addButton);

        card.add(nameLabel, BorderLayout.NORTH);
        card.add(controlPanel, BorderLayout.CENTER);
        return card;
    }

    private void refreshCart() {
        cartArea.setText("");
        if (order.isEmpty()) {
            cartArea.setText("Cart is empty");
            subtotalLabel.setText(CurrencyUtil.format(0));
            gstLabel.setText(CurrencyUtil.format(0));
            discountLabel.setText(CurrencyUtil.format(0));
            totalLabel.setText(CurrencyUtil.format(0));
            return;
        }

        StringBuilder sb = new StringBuilder();
        double subtotal = 0;
        for (OrderItem item : order.getItems()) {
            double lineTotal = item.getLineTotal();
            subtotal += lineTotal;
            sb.append(String.format("%-18s x%d  %s%n", item.getFoodItem().getItemName(), item.getQuantity(), CurrencyUtil.format(lineTotal)));
        }

        double gst = subtotal * 0.18;
        double discount = 0.0;
        try {
            discount = subtotal * (Double.parseDouble(discountField.getText().trim()) / 100.0);
        } catch (NumberFormatException ignored) {
        }
        double grandTotal = subtotal + gst - discount;

        subtotalLabel.setText(CurrencyUtil.format(subtotal));
        gstLabel.setText(CurrencyUtil.format(gst));
        discountLabel.setText(CurrencyUtil.format(discount));
        totalLabel.setText(CurrencyUtil.format(grandTotal));
        cartArea.append(sb.toString());
    }

    private void clearCart() {
        order.clear();
        refreshCart();
    }

    private void generateBill() {
        String customerName = customerField.getText().trim();
        if (customerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer name cannot be empty.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (order.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart cannot be empty.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double discount = Double.parseDouble(discountField.getText().trim());
            Bill bill = billingService.generateBill(customerName, order, discount);
            showReceipt(bill);
            order.clear();
            refreshCart();
            dashboard.refreshSummary();
            JOptionPane.showMessageDialog(this, "Bill saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to save bill: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showReceipt(Bill bill) {
        JTextArea receipt = new JTextArea();
        receipt.setEditable(false);
        receipt.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receipt.setText(String.format(
                "------------------------------------%n" +
                        "SMART RESTAURANT%n" +
                        "Bill No : BILL%03d%n" +
                        "Customer : %s%n" +
                        "Date : %s%n" +
                        "------------------------------------%n",
                bill.getBillId(), bill.getCustomerName(), bill.getDate()));
        for (OrderItem item : bill.getItems()) {
            receipt.append(String.format("%s x%d%n", item.getFoodItem().getItemName(), item.getQuantity()));
        }
        receipt.append("------------------------------------\n");
        receipt.append("Subtotal : " + CurrencyUtil.format(bill.getSubtotal()) + "\n");
        receipt.append("GST : " + CurrencyUtil.format(bill.getGst()) + "\n");
        receipt.append("Discount : " + CurrencyUtil.format(bill.getDiscount()) + "\n");
        receipt.append("Grand Total : " + CurrencyUtil.format(bill.getGrandTotal()) + "\n");
        receipt.append("------------------------------------\n");
        receipt.append("Thank You!\n");
        receipt.append("------------------------------------");
        JOptionPane.showMessageDialog(this, new JScrollPane(receipt), "Receipt", JOptionPane.PLAIN_MESSAGE);
    }
}
