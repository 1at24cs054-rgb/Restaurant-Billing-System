package ui;

import model.Admin;
import util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final Admin admin = new Admin("Admin");

    public LoginFrame() {
        setTitle("Login - The Paladar");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        // Background panel acting as the blurred food background placeholder
        JPanel backgroundPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_DARK, 0, getHeight(), new Color(20, 10, 5));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        UITheme.RoundedPanel loginCard = new UITheme.RoundedPanel(20, UITheme.BG_CARD);
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        loginCard.setPreferredSize(new Dimension(400, 350));

        JLabel logo = new JLabel("THE PALADAR");
        logo.setFont(UITheme.FONT_H1);
        logo.setForeground(UITheme.PRIMARY_ORANGE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel("Welcome Back");
        welcome.setFont(UITheme.FONT_BODY);
        welcome.setForeground(UITheme.TEXT_MUTED);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel userPanel = createInputPanel("Username", usernameField);
        JPanel passPanel = createInputPanel("Password", passwordField);

        JCheckBox rememberMe = new JCheckBox("Remember Me");
        rememberMe.setBackground(UITheme.BG_CARD);
        rememberMe.setForeground(UITheme.TEXT_MUTED);
        rememberMe.setFont(UITheme.FONT_SMALL);
        rememberMe.setFocusPainted(false);
        rememberMe.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginButton = new JButton("Login");
        UITheme.stylePrimaryButton(loginButton);
        loginButton.setMaximumSize(new Dimension(300, 40));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());

        JLabel forgotPass = new JLabel("Forgot Password?");
        forgotPass.setFont(UITheme.FONT_SMALL);
        forgotPass.setForeground(UITheme.TEXT_MUTED);
        forgotPass.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPass.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { forgotPass.setForeground(UITheme.PRIMARY_ORANGE); }
            @Override
            public void mouseExited(MouseEvent e) { forgotPass.setForeground(UITheme.TEXT_MUTED); }
        });

        loginCard.add(logo);
        loginCard.add(Box.createVerticalStrut(5));
        loginCard.add(welcome);
        loginCard.add(Box.createVerticalStrut(30));
        loginCard.add(userPanel);
        loginCard.add(Box.createVerticalStrut(15));
        loginCard.add(passPanel);
        loginCard.add(Box.createVerticalStrut(10));
        loginCard.add(rememberMe);
        loginCard.add(Box.createVerticalStrut(20));
        loginCard.add(loginButton);
        loginCard.add(Box.createVerticalStrut(15));
        loginCard.add(forgotPass);

        backgroundPanel.add(loginCard);
        setContentPane(backgroundPanel);
    }

    private JPanel createInputPanel(String labelText, JTextField field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BG_CARD);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.setMaximumSize(new Dimension(300, 50));

        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT_MUTED);
        label.setFont(UITheme.FONT_SMALL);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setBackground(UITheme.BG_SECONDARY);
        field.setForeground(UITheme.TEXT_WHITE);
        field.setCaretColor(UITheme.TEXT_WHITE);
        field.setFont(UITheme.FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setMaximumSize(new Dimension(300, 35));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        return panel;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (admin.authenticate(username, password)) {
            dispose();
            new Dashboard().setVisible(true);
        } else {
            UIManager.put("OptionPane.background", UITheme.BG_CARD);
            UIManager.put("Panel.background", UITheme.BG_CARD);
            UIManager.put("OptionPane.messageForeground", UITheme.TEXT_WHITE);
            JOptionPane.showMessageDialog(this, "Invalid Username or Password", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
