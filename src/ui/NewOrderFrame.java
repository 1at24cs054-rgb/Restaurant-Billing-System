package ui;

import model.Bill;
import model.Category;
import model.FoodItem;
import model.Order;
import model.OrderItem;
import service.BillingService;
import util.CurrencyUtil;
import util.UITheme;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;

public class NewOrderFrame extends JFrame {
    private final BillingService billingService = new BillingService();
    private final Order order = billingService.createOrder();
    private final Dashboard dashboard;
    private final List<Category> categories = new ArrayList<>();
    private final Map<String, List<FoodItem>> itemsByCategory = new HashMap<>();
    private final JPanel menuPanel = new JPanel();
    private final JPanel cartItemsPanel = new JPanel();
    private final JLabel subtotalLabel = new JLabel(CurrencyUtil.format(0));
    private final JLabel gstLabel = new JLabel(CurrencyUtil.format(0));
    private final JLabel discountLabel = new JLabel(CurrencyUtil.format(0));
    private final JLabel totalLabel = new JLabel(CurrencyUtil.format(0));
    private final JTextField customerField = new JTextField();
    private final JComboBox<String> paymentBox = new JComboBox<>(new String[]{"Cash", "UPI", "Credit Card", "Debit Card"});
    private final JComboBox<String> discountBox = new JComboBox<>(new String[]{"None", "Student (5%)", "Senior Citizen (10%)", "Festival Offer (15%)", "Staff (20%)"});
    private String selectedCategory = "Burgers";
    private final Map<String, String> categoryEmojis = new HashMap<>();

    public NewOrderFrame(Dashboard dashboard) {
        this.dashboard = dashboard;
        setTitle("New Order - The Paladar");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1350, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        initData();
        initUI();
        refreshCart();
    }

    private void initData() {
        categories.add(new Category(1, "Burgers"));
        categories.add(new Category(2, "Pizza"));
        categories.add(new Category(3, "Fries"));
        categories.add(new Category(4, "Drinks"));
        categories.add(new Category(5, "Ice Cream"));
        categories.add(new Category(6, "Sandwiches"));
        categories.add(new Category(7, "Pasta"));
        categories.add(new Category(8, "Coffee"));

        categoryEmojis.put("Burgers", "");
        categoryEmojis.put("Pizza", "");
        categoryEmojis.put("Fries", "");
        categoryEmojis.put("Drinks", "");
        categoryEmojis.put("Ice Cream", "");
        categoryEmojis.put("Sandwiches", "");
        categoryEmojis.put("Pasta", "");
        categoryEmojis.put("Coffee", "");

        itemsByCategory.put("Burgers", Arrays.asList(
                new FoodItem(1, "Veg Burger", "Burgers", 120, "resources/images/burgers/veg_burger.png"),
                new FoodItem(2, "Cheese Burger", "Burgers", 160, "resources/images/burgers/cheese_burger.png"),
                new FoodItem(3, "Chicken Burger", "Burgers", 180, "resources/images/burgers/chicken_burger.png"),
                new FoodItem(4, "Double Patty Burger", "Burgers", 220, "resources/images/burgers/double_patty_burger.png")
        ));
        itemsByCategory.put("Pizza", Arrays.asList(
                new FoodItem(5, "Margherita", "Pizza", 220, "resources/images/pizza/margherita.png"),
                new FoodItem(6, "Farmhouse", "Pizza", 260, "resources/images/pizza/farmhouse.png"),
                new FoodItem(7, "Veg Supreme", "Pizza", 280, "resources/images/pizza/veg_supreme.png"),
                new FoodItem(8, "Cheese Burst", "Pizza", 320, "resources/images/pizza/cheese_burst.png")
        ));
        itemsByCategory.put("Fries", Arrays.asList(
                new FoodItem(9, "Regular Fries", "Fries", 90, "resources/images/fries/regular_fries.png"),
                new FoodItem(10, "Cheese Fries", "Fries", 130, "resources/images/fries/cheese_fries.png"),
                new FoodItem(11, "Peri Peri Fries", "Fries", 150, "resources/images/fries/peri_peri_fries.png")
        ));
        itemsByCategory.put("Drinks", Arrays.asList(
                new FoodItem(12, "Coke", "Drinks", 60, "resources/images/drinks/coke.png"),
                new FoodItem(13, "Pepsi", "Drinks", 70, "resources/images/drinks/pepsi.png"),
                new FoodItem(14, "Sprite", "Drinks", 80, "resources/images/drinks/sprite.png"),
                new FoodItem(15, "Fanta", "Drinks", 70, "resources/images/drinks/fanta.png")
        ));
        itemsByCategory.put("Ice Cream", Arrays.asList(
                new FoodItem(16, "Vanilla", "Ice Cream", 80, "resources/images/icecream/vanilla.png"),
                new FoodItem(17, "Chocolate", "Ice Cream", 90, "resources/images/icecream/chocolate.png"),
                new FoodItem(18, "Strawberry", "Ice Cream", 95, "resources/images/icecream/strawberry.png"),
                new FoodItem(19, "Butterscotch", "Ice Cream", 100, "resources/images/icecream/butterscotch.png")
        ));
        itemsByCategory.put("Sandwiches", Arrays.asList(
                new FoodItem(20, "Club Sandwich", "Sandwiches", 140, "resources/images/sandwiches/club_sandwich.png"),
                new FoodItem(21, "Grilled Sandwich", "Sandwiches", 150, "resources/images/sandwiches/grilled_sandwich.png")
        ));
        itemsByCategory.put("Pasta", Arrays.asList(
                new FoodItem(22, "Pasta Alfredo", "Pasta", 180, "resources/images/pasta/pasta_alfredo.png"),
                new FoodItem(23, "Creamy Pasta", "Pasta", 190, "resources/images/pasta/creamy_pasta.png")
        ));
        itemsByCategory.put("Coffee", Arrays.asList(
                new FoodItem(24, "Espresso", "Coffee", 90, "resources/images/coffee/espresso.png"),
                new FoodItem(25, "Latte", "Coffee", 110, "resources/images/coffee/latte.png")
        ));
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(UITheme.BG_DARK);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        // LEFT PANEL - Categories
        JPanel leftPanel = new UITheme.RoundedPanel(20, UITheme.BG_CARD);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(250, 0));
        leftPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel logo = new JLabel("THE PALADAR");
        logo.setFont(new Font("Serif", Font.BOLD, 22));
        logo.setForeground(UITheme.PRIMARY_ORANGE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        leftPanel.add(logo);
        leftPanel.add(Box.createVerticalStrut(30));

        JLabel menuLabel = new JLabel("MENU");
        menuLabel.setFont(UITheme.FONT_BODY_BOLD);
        menuLabel.setForeground(UITheme.TEXT_MUTED);
        leftPanel.add(menuLabel);
        leftPanel.add(Box.createVerticalStrut(15));

        for (Category category : categories) {
            JButton btn = new JButton(categoryEmojis.getOrDefault(category.getName(), "") + category.getName());
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setMaximumSize(new Dimension(210, 45));
            btn.setFont(UITheme.FONT_BODY_BOLD);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            updateCategoryButtonAppearance(btn, category.getName().equals(selectedCategory));

            btn.addActionListener(e -> {
                selectedCategory = category.getName();
                for (Component comp : leftPanel.getComponents()) {
                    if (comp instanceof JButton) {
                        JButton b = (JButton) comp;
                        if (!b.getText().contains("Back")) {
                            updateCategoryButtonAppearance(b, b.getText().contains(category.getName()));
                        }
                    }
                }
                renderMenu();
            });
            leftPanel.add(btn);
            leftPanel.add(Box.createVerticalStrut(5));
        }

        leftPanel.add(Box.createVerticalGlue());
        
        JButton backBtn = new JButton("🔙 Dashboard");
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.setMaximumSize(new Dimension(210, 45));
        UITheme.styleSecondaryButton(backBtn);
        backBtn.addActionListener(e -> { dispose(); dashboard.setVisible(true); });
        leftPanel.add(backBtn);

        // CENTER PANEL - Food Items Grid
        menuPanel.setLayout(new GridLayout(0, 3, 20, 20));
        menuPanel.setBackground(UITheme.BG_DARK);
        
        JScrollPane menuScroll = new JScrollPane(menuPanel);
        menuScroll.setBackground(UITheme.BG_DARK);
        menuScroll.getViewport().setBackground(UITheme.BG_DARK);
        menuScroll.setBorder(null);
        menuScroll.getVerticalScrollBar().setUnitIncrement(16);

        // RIGHT PANEL - Cart
        JPanel rightPanel = new UITheme.RoundedPanel(20, UITheme.BG_CARD);
        rightPanel.setLayout(new BorderLayout(10, 10));
        rightPanel.setPreferredSize(new Dimension(350, 0));
        rightPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel cartTitle = new JLabel("Current Order");
        cartTitle.setFont(UITheme.FONT_H2);
        cartTitle.setForeground(UITheme.TEXT_WHITE);
        rightPanel.add(cartTitle, BorderLayout.NORTH);

        // Cart items area
        cartItemsPanel.setLayout(new BoxLayout(cartItemsPanel, BoxLayout.Y_AXIS));
        cartItemsPanel.setBackground(UITheme.BG_CARD);
        JScrollPane cartScroll = new JScrollPane(cartItemsPanel);
        cartScroll.setBorder(null);
        cartScroll.setBackground(UITheme.BG_CARD);
        cartScroll.getViewport().setBackground(UITheme.BG_CARD);
        rightPanel.add(cartScroll, BorderLayout.CENTER);

        // Cart Bottom Section (Inputs & Totals)
        JPanel cartBottom = new JPanel();
        cartBottom.setLayout(new BoxLayout(cartBottom, BoxLayout.Y_AXIS));
        cartBottom.setBackground(UITheme.BG_CARD);
        
        cartBottom.add(createInputRow("Customer", customerField));
        cartBottom.add(Box.createVerticalStrut(10));
        cartBottom.add(createComboBoxRow("Payment", paymentBox));
        cartBottom.add(Box.createVerticalStrut(10));
        cartBottom.add(createComboBoxRow("Discount", discountBox));
        
        // Add action listener to discount box to instantly calculate discount
        discountBox.addActionListener(e -> refreshCart());

        cartBottom.add(Box.createVerticalStrut(20));
        
        cartBottom.add(createTotalRow("Subtotal", subtotalLabel, false));
        cartBottom.add(createTotalRow("GST (18%)", gstLabel, false));
        cartBottom.add(createTotalRow("Discount", discountLabel, false));
        cartBottom.add(createTotalRow("Grand Total", totalLabel, true));
        
        cartBottom.add(Box.createVerticalStrut(20));

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBackground(UITheme.BG_CARD);
        JButton clearBtn = new JButton("Clear");
        UITheme.styleSecondaryButton(clearBtn);
        clearBtn.addActionListener(e -> clearCart());
        
        JButton billBtn = new JButton("Generate Bill");
        UITheme.stylePrimaryButton(billBtn);
        billBtn.addActionListener(e -> generateBill());
        
        btnPanel.add(clearBtn);
        btnPanel.add(billBtn);
        cartBottom.add(btnPanel);

        rightPanel.add(cartBottom, BorderLayout.SOUTH);

        main.add(leftPanel, BorderLayout.WEST);
        main.add(menuScroll, BorderLayout.CENTER);
        main.add(rightPanel, BorderLayout.EAST);
        
        setContentPane(main);
        renderMenu();
    }

    private void updateCategoryButtonAppearance(JButton btn, boolean isSelected) {
        if (isSelected) {
            btn.setBackground(UITheme.PRIMARY_ORANGE);
            btn.setForeground(UITheme.TEXT_WHITE);
        } else {
            btn.setBackground(UITheme.BG_CARD);
            btn.setForeground(UITheme.TEXT_MUTED);
        }
    }

    private JPanel createInputRow(String labelText, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(UITheme.BG_CARD);
        JLabel l = new JLabel(labelText);
        l.setForeground(UITheme.TEXT_MUTED);
        l.setFont(UITheme.FONT_BODY);
        l.setPreferredSize(new Dimension(80, 30));
        
        field.setBackground(UITheme.BG_SECONDARY);
        field.setForeground(UITheme.TEXT_WHITE);
        field.setCaretColor(UITheme.TEXT_WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        p.add(l, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel createComboBoxRow(String labelText, JComboBox<String> box) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(UITheme.BG_CARD);
        JLabel l = new JLabel(labelText);
        l.setForeground(UITheme.TEXT_MUTED);
        l.setFont(UITheme.FONT_BODY);
        l.setPreferredSize(new Dimension(80, 30));
        
        box.setBackground(UITheme.BG_SECONDARY);
        box.setForeground(UITheme.TEXT_WHITE);
        
        p.add(l, BorderLayout.WEST);
        p.add(box, BorderLayout.CENTER);
        return p;
    }

    private JPanel createTotalRow(String labelText, JLabel valueLabel, boolean isGrandTotal) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(new EmptyBorder(5, 0, 5, 0));
        JLabel l = new JLabel(labelText);
        if (isGrandTotal) {
            l.setFont(UITheme.FONT_H3);
            l.setForeground(UITheme.TEXT_WHITE);
            valueLabel.setFont(UITheme.FONT_H3);
            valueLabel.setForeground(UITheme.PRIMARY_ORANGE);
        } else {
            l.setFont(UITheme.FONT_BODY);
            l.setForeground(UITheme.TEXT_MUTED);
            valueLabel.setFont(UITheme.FONT_BODY);
            valueLabel.setForeground(UITheme.TEXT_WHITE);
        }
        p.add(l, BorderLayout.WEST);
        p.add(valueLabel, BorderLayout.EAST);
        return p;
    }

    private void renderMenu() {
        menuPanel.removeAll();
        for (FoodItem item : itemsByCategory.getOrDefault(selectedCategory, new ArrayList<>())) {
            menuPanel.add(createFoodCard(item));
        }
        menuPanel.revalidate();
        menuPanel.repaint();
    }

    private JPanel createFoodCard(FoodItem item) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(15, UITheme.BG_CARD);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackgroundColor(UITheme.BG_SECONDARY);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackgroundColor(UITheme.BG_CARD);
            }
        });

        // Image
        JLabel imageLabel = new JLabel("", SwingConstants.CENTER);
        try {
            File f = new File(item.getImagePath());
            if (f.exists()) {
                BufferedImage img = ImageIO.read(f);
                Image scaled = img.getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaled));
            } else {
                imageLabel.setText("No Image");
                imageLabel.setForeground(UITheme.TEXT_MUTED);
            }
        } catch (Exception ignored) { }

        // Info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(item.getItemName());
        nameLabel.setFont(UITheme.FONT_BODY_BOLD);
        nameLabel.setForeground(UITheme.TEXT_WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel priceLabel = new JLabel(CurrencyUtil.format(item.getPrice()));
        priceLabel.setFont(UITheme.FONT_H3);
        priceLabel.setForeground(UITheme.PRIMARY_ORANGE);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        controls.setOpaque(false);
        JButton minus = new JButton("-");
        JButton plus = new JButton("+");
        
        styleCircleButton(minus);
        styleCircleButton(plus);
        
        minus.addActionListener(e -> { billingService.decreaseQuantity(order, item); refreshCart(); });
        plus.addActionListener(e -> { billingService.increaseQuantity(order, item); refreshCart(); });
        
        controls.add(minus);
        controls.add(plus);

        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(priceLabel);
        infoPanel.add(Box.createVerticalStrut(15));
        infoPanel.add(controls);

        card.add(imageLabel, BorderLayout.CENTER);
        card.add(infoPanel, BorderLayout.SOUTH);
        return card;
    }

    private void styleCircleButton(JButton btn) {
        btn.setPreferredSize(new Dimension(35, 35));
        btn.setBackground(UITheme.BG_DARK);
        btn.setForeground(UITheme.TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setFont(UITheme.FONT_H3);
        btn.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(UITheme.PRIMARY_ORANGE); }
            public void mouseExited(MouseEvent e) { btn.setBackground(UITheme.BG_DARK); }
        });
    }

    private void refreshCart() {
        cartItemsPanel.removeAll();
        if (order.isEmpty()) {
            JLabel emptyLabel = new JLabel("Cart is empty");
            emptyLabel.setForeground(UITheme.TEXT_MUTED);
            emptyLabel.setFont(UITheme.FONT_BODY);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            cartItemsPanel.add(Box.createVerticalStrut(50));
            cartItemsPanel.add(emptyLabel);
            
            subtotalLabel.setText(CurrencyUtil.format(0));
            gstLabel.setText(CurrencyUtil.format(0));
            discountLabel.setText(CurrencyUtil.format(0));
            totalLabel.setText(CurrencyUtil.format(0));
        } else {
            double subtotal = 0;
            for (OrderItem item : order.getItems()) {
                subtotal += item.getLineTotal();
                
                JPanel row = new JPanel(new BorderLayout(5, 5));
                row.setBackground(UITheme.BG_CARD);
                row.setBorder(new EmptyBorder(5, 0, 10, 0));
                
                JLabel nameQty = new JLabel(item.getFoodItem().getItemName() + " x" + item.getQuantity());
                nameQty.setForeground(UITheme.TEXT_WHITE);
                nameQty.setFont(UITheme.FONT_BODY);
                
                JLabel pLabel = new JLabel(CurrencyUtil.format(item.getLineTotal()));
                pLabel.setForeground(UITheme.PRIMARY_ORANGE);
                pLabel.setFont(UITheme.FONT_BODY_BOLD);
                
                row.add(nameQty, BorderLayout.WEST);
                row.add(pLabel, BorderLayout.EAST);
                
                // Add mini separator
                JSeparator sep = new JSeparator();
                sep.setForeground(UITheme.BORDER_COLOR);
                sep.setBackground(UITheme.BORDER_COLOR);
                row.add(sep, BorderLayout.SOUTH);
                
                cartItemsPanel.add(row);
            }
            
            double gst = subtotal * 0.18;
            double discountPercent = getDiscountPercent();
            double discount = subtotal * (discountPercent / 100.0);
            double grandTotal = subtotal + gst - discount;
            
            subtotalLabel.setText(CurrencyUtil.format(subtotal));
            gstLabel.setText(CurrencyUtil.format(gst));
            discountLabel.setText(CurrencyUtil.format(discount));
            totalLabel.setText(CurrencyUtil.format(grandTotal));
        }
        cartItemsPanel.revalidate();
        cartItemsPanel.repaint();
    }

    private double getDiscountPercent() {
        String selection = (String) discountBox.getSelectedItem();
        if (selection == null) return 0;
        if ("Student (5%)".equals(selection)) return 5;
        if ("Senior Citizen (10%)".equals(selection)) return 10;
        if ("Festival Offer (15%)".equals(selection)) return 15;
        if ("Staff (20%)".equals(selection)) return 20;
        return 0;
    }

    private void clearCart() {
        order.clear();
        refreshCart();
    }

    private void generateBill() {
        String customerName = customerField.getText().trim();
        if (customerName.isEmpty()) {
            UIManager.put("OptionPane.background", UITheme.BG_CARD);
            UIManager.put("Panel.background", UITheme.BG_CARD);
            UIManager.put("OptionPane.messageForeground", UITheme.TEXT_WHITE);
            JOptionPane.showMessageDialog(this, "Customer name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (order.isEmpty()) {
            UIManager.put("OptionPane.background", UITheme.BG_CARD);
            UIManager.put("Panel.background", UITheme.BG_CARD);
            UIManager.put("OptionPane.messageForeground", UITheme.TEXT_WHITE);
            JOptionPane.showMessageDialog(this, "Cart cannot be empty.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double discountPercent = getDiscountPercent();
            Bill bill = billingService.generateBill(customerName, order, discountPercent, (String) paymentBox.getSelectedItem());
            new ReceiptDialog(this, bill).setVisible(true);
            order.clear();
            refreshCart();
            dashboard.refreshSummary();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
