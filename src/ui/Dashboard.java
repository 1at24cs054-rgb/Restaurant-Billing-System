package ui;

import service.BillingService;
import util.CurrencyUtil;
import util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Dashboard extends JFrame {
    private final BillingService billingService = new BillingService();
    private final JLabel salesLabel = new JLabel();
    private final JLabel billsLabel = new JLabel();
    private final JLabel bestSellerLabel = new JLabel("Classic Burger"); // Mock data for now
    private final JLabel avgBillLabel = new JLabel();
    private JLabel timeLabel;

    public Dashboard() {
        setTitle("Dashboard - The Paladar");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        initUI();
        refreshSummary();
        startClock();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG_DARK);

        // Top Navigation Bar
        main.add(createNavBar(), BorderLayout.NORTH);

        // Body Content
        JPanel bodyPanel = new JPanel(new BorderLayout(20, 20));
        bodyPanel.setBackground(UITheme.BG_DARK);
        bodyPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Left Side (Hero + Cards + Actions)
        JPanel leftPanel = new JPanel(new BorderLayout(0, 30));
        leftPanel.setBackground(UITheme.BG_DARK);

        // Hero Section
        JPanel heroPanel = new UITheme.RoundedPanel(20, UITheme.BG_CARD);
        heroPanel.setLayout(new BorderLayout());
        heroPanel.setPreferredSize(new Dimension(800, 150));
        heroPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        JLabel welcomeLabel = new JLabel("Good Morning, Admin");
        welcomeLabel.setFont(UITheme.FONT_H1);
        welcomeLabel.setForeground(UITheme.TEXT_WHITE);
        heroPanel.add(welcomeLabel, BorderLayout.WEST);

        leftPanel.add(heroPanel, BorderLayout.NORTH);

        // Cards Section
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setBackground(UITheme.BG_DARK);
        cardsPanel.add(createSummaryCard("Today's Sales", salesLabel));
        cardsPanel.add(createSummaryCard("Number of Bills", billsLabel));
        cardsPanel.add(createSummaryCard("Best Seller", bestSellerLabel));
        cardsPanel.add(createSummaryCard("Average Bill", avgBillLabel));
        
        leftPanel.add(cardsPanel, BorderLayout.CENTER);

        // Action Buttons
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        actionsPanel.setBackground(UITheme.BG_DARK);
        
        JButton newOrderBtn = new JButton("New Order");
        JButton viewBillsBtn = new JButton("View Bills");
        JButton analyticsBtn = new JButton("Analytics");
        
        UITheme.stylePrimaryButton(newOrderBtn);
        UITheme.styleSecondaryButton(viewBillsBtn);
        UITheme.styleSecondaryButton(analyticsBtn);

        newOrderBtn.setPreferredSize(new Dimension(160, 45));
        viewBillsBtn.setPreferredSize(new Dimension(160, 45));
        analyticsBtn.setPreferredSize(new Dimension(160, 45));

        newOrderBtn.addActionListener(e -> { dispose(); new NewOrderFrame(this).setVisible(true); });
        viewBillsBtn.addActionListener(e -> { dispose(); new ViewBillsFrame(this).setVisible(true); });
        analyticsBtn.addActionListener(e -> { dispose(); new AnalyticsFrame(this).setVisible(true); });

        actionsPanel.add(newOrderBtn);
        actionsPanel.add(viewBillsBtn);
        actionsPanel.add(analyticsBtn);
        
        leftPanel.add(actionsPanel, BorderLayout.SOUTH);

        // Right Side (Featured Image & Quote)
        JPanel rightPanel = new JPanel(new BorderLayout(0, 20));
        rightPanel.setBackground(UITheme.BG_DARK);
        rightPanel.setPreferredSize(new Dimension(300, 0));

        JPanel featuredImagePanel = new JPanel(new BorderLayout()) {
            private Image img = null;
            {
                try {
                    java.io.File imgFile = new java.io.File("resources/images/featured.jpg");
                    if (imgFile.exists()) {
                        img = javax.imageio.ImageIO.read(imgFile);
                    }
                } catch (Exception ex) {}
            }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (img != null) {
                    g2.clip(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
                    double scaleX = (double) getWidth() / img.getWidth(null);
                    double scaleY = (double) getHeight() / img.getHeight(null);
                    double scale = Math.max(scaleX, scaleY);
                    int dw = (int) (img.getWidth(null) * scale);
                    int dh = (int) (img.getHeight(null) * scale);
                    int dx = (getWidth() - dw) / 2;
                    int dy = (getHeight() - dh) / 2;
                    g2.drawImage(img, dx, dy, dw, dh, null);
                } else {
                    g2.setColor(UITheme.BG_CARD);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                }
                g2.dispose();
            }
        };
        featuredImagePanel.setOpaque(false);

        JLabel quoteLabel = new JLabel("<html><center><i>\"Serving Happiness Since 2026\"</i></center></html>", SwingConstants.CENTER);
        quoteLabel.setFont(UITheme.FONT_BODY);
        quoteLabel.setForeground(UITheme.TEXT_MUTED);

        rightPanel.add(featuredImagePanel, BorderLayout.CENTER);
        rightPanel.add(quoteLabel, BorderLayout.SOUTH);

        bodyPanel.add(leftPanel, BorderLayout.CENTER);
        bodyPanel.add(rightPanel, BorderLayout.EAST);

        main.add(bodyPanel, BorderLayout.CENTER);
        setContentPane(main);
    }

    private JPanel createNavBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(UITheme.BG_CARD);
        navBar.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        // Left: Logo
        JLabel logoLabel = new JLabel("THE PALADAR");
        logoLabel.setFont(new Font("Serif", Font.BOLD, 22));
        logoLabel.setForeground(UITheme.PRIMARY_ORANGE);
        navBar.add(logoLabel, BorderLayout.WEST);

        // Center: Links
        JPanel linksPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 0));
        linksPanel.setBackground(UITheme.BG_CARD);
        linksPanel.add(createNavLink("Dashboard", true));
        linksPanel.add(createNavLink("New Order", false));
        linksPanel.add(createNavLink("View Bills", false));
        linksPanel.add(createNavLink("Analytics", false));
        navBar.add(linksPanel, BorderLayout.CENTER);

        // Right: Profile & Time
        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        rightNav.setBackground(UITheme.BG_CARD);

        timeLabel = new JLabel();
        timeLabel.setForeground(UITheme.TEXT_MUTED);
        timeLabel.setFont(UITheme.FONT_BODY);

        JLabel userIcon = new JLabel("👤 Admin");
        userIcon.setForeground(UITheme.TEXT_WHITE);
        userIcon.setFont(UITheme.FONT_BODY_BOLD);

        JLabel logoutBtn = new JLabel("Logout");
        logoutBtn.setForeground(UITheme.PRIMARY_ORANGE);
        logoutBtn.setFont(UITheme.FONT_BODY_BOLD);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        rightNav.add(timeLabel);
        rightNav.add(userIcon);
        rightNav.add(logoutBtn);
        navBar.add(rightNav, BorderLayout.EAST);

        return navBar;
    }

    private JLabel createNavLink(String text, boolean active) {
        JLabel link = new JLabel(text);
        link.setFont(UITheme.FONT_BODY_BOLD);
        link.setForeground(active ? UITheme.PRIMARY_ORANGE : UITheme.TEXT_WHITE);
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (!active) {
            link.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { link.setForeground(UITheme.PRIMARY_ORANGE_HOVER); }
                @Override
                public void mouseExited(MouseEvent e) { link.setForeground(UITheme.TEXT_WHITE); }
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (text.equals("New Order")) {
                        dispose(); new NewOrderFrame(Dashboard.this).setVisible(true);
                    } else if (text.equals("View Bills")) {
                        dispose(); new ViewBillsFrame(Dashboard.this).setVisible(true);
                    } else if (text.equals("Analytics")) {
                        dispose(); new AnalyticsFrame(Dashboard.this).setVisible(true);
                    }
                }
            });
        }
        return link;
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(15, UITheme.BG_CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_BODY);
        titleLabel.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_H1);
        valueLabel.setForeground(UITheme.TEXT_WHITE);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(valueLabel);

        return card;
    }

    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            timeLabel.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")));
        });
        timer.start();
    }

    public void refreshSummary() {
        double sales = billingService.getTodaySales();
        int bills = billingService.getBillCount();
        salesLabel.setText(CurrencyUtil.format(sales));
        billsLabel.setText(String.valueOf(bills));
        if (bills > 0) {
            avgBillLabel.setText(CurrencyUtil.format(sales / bills));
        } else {
            avgBillLabel.setText(CurrencyUtil.format(0));
        }
    }
}
