package ui;

import util.UITheme;

import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JFrame {

    private JProgressBar progressBar;

    public SplashScreen() {
        setUndecorated(true);
        setSize(800, 500);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);

        initUI();
        startLoading();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(UITheme.BG_DARK);
        
        // Center content
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(UITheme.BG_DARK);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(120, 0, 0, 0));

        JLabel logo = new JLabel("THE PALADAR");
        logo.setFont(UITheme.FONT_LOGO);
        logo.setForeground(UITheme.PRIMARY_ORANGE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Experience Premium Dining");
        tagline.setFont(UITheme.FONT_H3);
        tagline.setForeground(UITheme.TEXT_MUTED);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(logo);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(tagline);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Progress bar at the bottom
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout());
        bottomPanel.setBackground(UITheme.BG_DARK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 50, 50, 50));

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setForeground(UITheme.PRIMARY_ORANGE);
        progressBar.setBackground(UITheme.BG_CARD);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(700, 6));

        bottomPanel.add(progressBar, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void startLoading() {
        Timer timer = new Timer(30, e -> {
            int current = progressBar.getValue();
            if (current < 100) {
                progressBar.setValue(current + 1);
            } else {
                ((Timer) e.getSource()).stop();
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        timer.start();
    }
}
