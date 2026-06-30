package util;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class UITheme {

    // Colors
    public static final Color BG_DARK = new Color(15, 15, 15);
    public static final Color BG_CARD = new Color(24, 24, 24);
    public static final Color BG_SECONDARY = new Color(26, 26, 26);
    public static final Color PRIMARY_ORANGE = new Color(255, 122, 0); // #FF7A00
    public static final Color PRIMARY_ORANGE_HOVER = new Color(255, 140, 30);
    public static final Color TEXT_WHITE = new Color(255, 255, 255);
    public static final Color TEXT_MUTED = new Color(170, 170, 170);
    public static final Color BORDER_COLOR = new Color(40, 40, 40);
    public static final Color ERROR_COLOR = new Color(230, 70, 70);
    public static final Color SUCCESS_COLOR = new Color(60, 180, 80);

    // Fonts
    public static final Font FONT_LOGO = new Font("Serif", Font.BOLD, 32);
    public static final Font FONT_H1 = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_H2 = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_H3 = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);

    // Custom Rounded Panel
    public static class RoundedPanel extends JPanel {
        private int cornerRadius;
        private Color backgroundColor;

        public RoundedPanel(int radius, Color bgColor) {
            super();
            this.cornerRadius = radius;
            this.backgroundColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));
            g2.dispose();
        }
        
        public void setBackgroundColor(Color color) {
            this.backgroundColor = color;
            repaint();
        }
    }

    // Apply primary button styling
    public static void stylePrimaryButton(JButton button) {
        button.setBackground(PRIMARY_ORANGE);
        button.setForeground(TEXT_WHITE);
        button.setFont(FONT_BODY_BOLD);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_ORANGE_HOVER);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_ORANGE);
            }
        });
    }

    // Apply secondary/outline button styling
    public static void styleSecondaryButton(JButton button) {
        button.setBackground(BG_CARD);
        button.setForeground(TEXT_WHITE);
        button.setFont(FONT_BODY_BOLD);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(PRIMARY_ORANGE, 1));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(BG_SECONDARY);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(BG_CARD);
            }
        });
    }
}
