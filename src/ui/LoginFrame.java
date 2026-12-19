package ui;

import model.User;
import service.AuthService;
import ui.components.NotificationPanel;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Screen 1.1: Modern Cinematic Login Interface with CineSeat branding,
 * credential validation, password visibility toggle, and authentication against SQLite.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JCheckBox showPasswordCheckBox;
    private final NotificationPanel notificationPanel;
    private final JButton loginButton;
    private final JButton registerButton;

    public LoginFrame() {
        this.authService = AuthService.getInstance();

        setTitle("CineReserve — Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UITheme.COLOR_BG_MAIN);

        // Root container with padding
        JPanel rootPanel = new JPanel();
        rootPanel.setLayout(new BoxLayout(rootPanel, BoxLayout.Y_AXIS));
        rootPanel.setBackground(UITheme.COLOR_BG_MAIN);
        rootPanel.setBorder(new EmptyBorder(28, 32, 28, 32));

        // 1. CineSeat Logo & Cinematic Header
        JLabel logoIcon = new JLabel("C / R");
        logoIcon.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        logoIcon.setFont(new Font("SansSerif", Font.PLAIN, 42));
        logoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandTitle = new JLabel("Welcome back.");
        brandTitle.setFont(UITheme.FONT_HEADER_LARGE);
        brandTitle.setForeground(UITheme.COLOR_ACCENT);
        brandTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Your next movie night starts here.");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. Notification Panel for Errors
        notificationPanel = new NotificationPanel();
        notificationPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        notificationPanel.setMaximumSize(new Dimension(380, 45));

        // 3. Login Card Panel
        JPanel cardPanel = UITheme.createCardPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(new EmptyBorder(24, 20, 24, 20));
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.setMaximumSize(new Dimension(380, 330));

        JLabel loginHeader = new JLabel("Sign in to CineReserve");
        loginHeader.setFont(UITheme.FONT_HEADER_SMALL);
        loginHeader.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        loginHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username / Email field
        JLabel userLabel = new JLabel("Username or Email");
        userLabel.setFont(UITheme.FONT_SMALL_BOLD);
        userLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = UITheme.createTextField(20);
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Password field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UITheme.FONT_SMALL_BOLD);
        passLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = UITheme.createPasswordField(20);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Password visibility toggle
        showPasswordCheckBox = new JCheckBox("Show Password");
        showPasswordCheckBox.setFont(UITheme.FONT_SMALL);
        showPasswordCheckBox.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        showPasswordCheckBox.setOpaque(false);
        showPasswordCheckBox.setFocusPainted(false);
        showPasswordCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPasswordCheckBox.addActionListener(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        // Login Action Button
        loginButton = UITheme.createAccentButton("Sign In");
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginButton.addActionListener(e -> performLogin());

        // Enter key listener
        passwordField.addActionListener(e -> performLogin());
        usernameField.addActionListener(e -> performLogin());

        cardPanel.add(loginHeader);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(userLabel);
        cardPanel.add(Box.createVerticalStrut(4));
        cardPanel.add(usernameField);
        cardPanel.add(Box.createVerticalStrut(12));
        cardPanel.add(passLabel);
        cardPanel.add(Box.createVerticalStrut(4));
        cardPanel.add(passwordField);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(showPasswordCheckBox);
        cardPanel.add(Box.createVerticalStrut(16));
        cardPanel.add(loginButton);

        // 4. Registration & Demo Shortcuts
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setOpaque(false);
        footerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        registerRow.setOpaque(false);
        JLabel noAccountLabel = new JLabel("Don't have an account?");
        noAccountLabel.setFont(UITheme.FONT_BODY);
        noAccountLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        registerButton = new JButton("Register Now");
        registerButton.setFont(UITheme.FONT_BODY_BOLD);
        registerButton.setForeground(UITheme.COLOR_ACCENT);
        registerButton.setContentAreaFilled(false);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.addActionListener(e -> openRegisterFrame());

        registerRow.add(noAccountLabel);
        registerRow.add(registerButton);

        // Demo quick fill buttons for viva/evaluation convenience
        JPanel demoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        demoRow.setOpaque(false);
        JLabel demoLabel = new JLabel("Try the demo:");
        demoLabel.setFont(UITheme.FONT_SMALL);
        demoLabel.setForeground(UITheme.COLOR_TEXT_MUTED);

        JButton fillAdminBtn = createDemoPill("Admin", () -> {
            usernameField.setText("admin");
            passwordField.setText("admin123");
        });
        JButton fillUserBtn = createDemoPill("Moviegoer", () -> {
            usernameField.setText("john_doe");
            passwordField.setText("password123");
        });

        demoRow.add(demoLabel);
        demoRow.add(fillAdminBtn);
        demoRow.add(fillUserBtn);

        footerPanel.add(registerRow);
        footerPanel.add(Box.createVerticalStrut(10));
        footerPanel.add(demoRow);

        // Assembly
        rootPanel.add(logoIcon);
        rootPanel.add(brandTitle);
        rootPanel.add(Box.createVerticalStrut(2));
        rootPanel.add(subtitle);
        rootPanel.add(Box.createVerticalStrut(16));
        rootPanel.add(notificationPanel);
        rootPanel.add(Box.createVerticalStrut(10));
        rootPanel.add(cardPanel);
        rootPanel.add(Box.createVerticalStrut(16));
        rootPanel.add(footerPanel);

        rootPanel.setPreferredSize(new Dimension(430, 700));
        JPanel art = new JPanel(new BorderLayout()) {
            final java.awt.image.BufferedImage backdrop = util.MovieImageLoader.loadRawImage("assets/movies/interstellar/poster.jpg");
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                if (backdrop != null) {
                    double scale = Math.max((double)getWidth()/backdrop.getWidth(), (double)getHeight()/backdrop.getHeight());
                    int w=(int)(backdrop.getWidth()*scale), h=(int)(backdrop.getHeight()*scale);
                    g.drawImage(backdrop, (getWidth()-w)/2, (getHeight()-h)/2, w,h,null);
                }
                g.setPaint(new GradientPaint(0,0,new Color(13,16,23,30),0,getHeight(),new Color(13,16,23,250)));
                g.fillRect(0,0,getWidth(),getHeight()); g.dispose();
            }
        };
        art.setBorder(new EmptyBorder(36,36,42,36));
        JLabel mark=new JLabel("CINERESERVE"); mark.setFont(new Font("Segoe UI",Font.BOLD,17)); mark.setForeground(Color.WHITE);
        JLabel message=new JLabel("<html><span style='font-size:32px'>Great stories.<br>Your favourite seat.</span><br><br>Explore the view before you book.</html>");
        message.setForeground(UITheme.COLOR_TEXT_PRIMARY); message.setFont(UITheme.FONT_BODY_LARGE);
        art.add(mark,BorderLayout.NORTH); art.add(message,BorderLayout.SOUTH);
        setLayout(new BorderLayout()); add(art,BorderLayout.CENTER); add(rootPanel,BorderLayout.EAST);
    }

    private JButton createDemoPill(String title, Runnable action) {
        JButton pill = new JButton(title);
        pill.setFont(UITheme.FONT_SMALL);
        pill.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        pill.setBackground(UITheme.COLOR_BG_SECONDARY);
        pill.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        pill.setFocusPainted(false);
        pill.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pill.addActionListener(e -> action.run());
        return pill;
    }

    private void performLogin() {
        if (!loginButton.isEnabled()) return;
        notificationPanel.clear();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");

        // Execute authentication on background thread to keep UI responsive
        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return authService.login(username, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Sign In");
                try {
                    User user = get();
                    if (user != null) {
                        openDashboard(user);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    notificationPanel.showMessage(cause.getMessage(), NotificationPanel.Type.ERROR);
                }
            }
        };
        worker.execute();
    }

    private void openDashboard(User user) {
        dispose();
        SwingUtilities.invokeLater(() -> {
            DashboardFrame dashboard = new DashboardFrame(user);
            dashboard.setVisible(true);
        });
    }

    private void openRegisterFrame() {
        dispose();
        SwingUtilities.invokeLater(() -> {
            RegisterFrame registerFrame = new RegisterFrame();
            registerFrame.setVisible(true);
        });
    }
}

