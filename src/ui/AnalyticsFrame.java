package ui;

import service.BillingService;
import util.CurrencyUtil;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AnalyticsFrame extends JFrame {
    private final Dashboard dashboard;
    private final BillingService billingService = new BillingService();

    public AnalyticsFrame(Dashboard dashboard) {
        this.dashboard = dashboard;
        setTitle("Analytics - The Paladar");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBorder(new EmptyBorder(20, 30, 20, 30));
        main.setBackground(UITheme.BG_DARK);

        // Header Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BG_DARK);
        
        JLabel titleLabel = new JLabel("Restaurant Analytics");
        titleLabel.setFont(UITheme.FONT_H1);
        titleLabel.setForeground(UITheme.TEXT_WHITE);
        
        JButton backBtn = new JButton("🔙 Dashboard");
        UITheme.styleSecondaryButton(backBtn);
        backBtn.setPreferredSize(new Dimension(140, 40));
        backBtn.addActionListener(e -> { dispose(); dashboard.setVisible(true); });
        
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(backBtn, BorderLayout.EAST);
        
        main.add(topPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(UITheme.BG_DARK);

        // Top Cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsPanel.setBackground(UITheme.BG_DARK);
        
        cardsPanel.add(createStatCard("Today's Revenue", CurrencyUtil.format(billingService.getTodaySales())));
        cardsPanel.add(createStatCard("Total Orders", String.valueOf(billingService.getBillCount())));
        cardsPanel.add(createStatCard("Best Seller", "Cheese Burger")); // Mock
        cardsPanel.add(createStatCard("Average Bill", billingService.getBillCount() > 0 ? 
            CurrencyUtil.format(billingService.getTodaySales() / billingService.getBillCount()) : CurrencyUtil.format(0)));
            
        contentPanel.add(cardsPanel, BorderLayout.NORTH);

        // Charts Area
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsPanel.setBackground(UITheme.BG_DARK);
        
        chartsPanel.add(createMockBarChart("Weekly Sales Trend"));
        chartsPanel.add(createMockCategoryChart("Category Wise Sales"));

        contentPanel.add(chartsPanel, BorderLayout.CENTER);
        
        main.add(contentPanel, BorderLayout.CENTER);
        setContentPane(main);
    }

    private JPanel createStatCard(String title, String value) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(15, UITheme.BG_CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(25, 25, 25, 25));
        
        JLabel tLabel = new JLabel(title);
        tLabel.setFont(UITheme.FONT_BODY);
        tLabel.setForeground(UITheme.TEXT_MUTED);
        tLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel vLabel = new JLabel(value);
        vLabel.setFont(UITheme.FONT_H2);
        vLabel.setForeground(UITheme.PRIMARY_ORANGE);
        vLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(tLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(vLabel);
        
        return card;
    }

    private JPanel createMockBarChart(String title) {
        UITheme.RoundedPanel panel = new UITheme.RoundedPanel(15, UITheme.BG_CARD);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel tLabel = new JLabel(title);
        tLabel.setFont(UITheme.FONT_H3);
        tLabel.setForeground(UITheme.TEXT_WHITE);
        panel.add(tLabel, BorderLayout.NORTH);
        
        JPanel chart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int[] data = {120, 180, 150, 220, 190, 250, 300};
                String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
                
                int w = getWidth();
                int h = getHeight();
                int barWidth = 30;
                int spacing = (w - (data.length * barWidth)) / (data.length + 1);
                
                int max = 300;
                
                g2.setColor(UITheme.BORDER_COLOR);
                g2.drawLine(0, h - 20, w, h - 20); // X axis
                
                for (int i = 0; i < data.length; i++) {
                    int barH = (int) (((double) data[i] / max) * (h - 40));
                    int x = spacing + (i * (barWidth + spacing));
                    int y = h - 20 - barH;
                    
                    g2.setColor(UITheme.PRIMARY_ORANGE);
                    g2.fillRoundRect(x, y, barWidth, barH, 10, 10);
                    
                    g2.setColor(UITheme.TEXT_MUTED);
                    g2.setFont(UITheme.FONT_SMALL);
                    g2.drawString(days[i], x + 3, h - 5);
                }
            }
        };
        chart.setOpaque(false);
        panel.add(chart, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMockCategoryChart(String title) {
        UITheme.RoundedPanel panel = new UITheme.RoundedPanel(15, UITheme.BG_CARD);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel tLabel = new JLabel(title);
        tLabel.setFont(UITheme.FONT_H3);
        tLabel.setForeground(UITheme.TEXT_WHITE);
        panel.add(tLabel, BorderLayout.NORTH);
        
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        list.add(createCategoryRow("Burgers", 45));
        list.add(Box.createVerticalStrut(15));
        list.add(createCategoryRow("Pizza", 30));
        list.add(Box.createVerticalStrut(15));
        list.add(createCategoryRow("Drinks", 15));
        list.add(Box.createVerticalStrut(15));
        list.add(createCategoryRow("Ice Cream", 10));
        
        panel.add(list, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createCategoryRow(String cat, int percent) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        
        JLabel l = new JLabel(cat);
        l.setForeground(UITheme.TEXT_WHITE);
        l.setFont(UITheme.FONT_BODY);
        l.setPreferredSize(new Dimension(80, 20));
        
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(percent);
        bar.setForeground(UITheme.PRIMARY_ORANGE);
        bar.setBackground(UITheme.BG_SECONDARY);
        bar.setBorderPainted(false);
        
        JLabel pct = new JLabel(percent + "%");
        pct.setForeground(UITheme.TEXT_MUTED);
        pct.setFont(UITheme.FONT_SMALL);
        
        p.add(l, BorderLayout.WEST);
        p.add(bar, BorderLayout.CENTER);
        p.add(pct, BorderLayout.EAST);
        return p;
    }
}
