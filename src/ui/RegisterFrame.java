package ui;

import model.User;
import service.AuthService;
import ui.components.NotificationPanel;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Screen 1.2: Customer Registration Interface with validation rules,
 * salted password hashing, and navigation back to Login.
 */
public class RegisterFrame extends JFrame {

    private final AuthService authService;
    private final JTextField fullNameField;
    private final JTextField emailField;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;
    private final NotificationPanel notificationPanel;
    private final JButton registerButton;
    private final JButton backToLoginButton;

    public RegisterFrame() {
        this.authService = AuthService.getInstance();

        setTitle("CineSeat - Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 680);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UITheme.COLOR_BG_MAIN);

        JPanel rootPanel = new JPanel();
        rootPanel.setLayout(new BoxLayout(rootPanel, BoxLayout.Y_AXIS));
        rootPanel.setBackground(UITheme.COLOR_BG_MAIN);
        rootPanel.setBorder(new EmptyBorder(24, 40, 24, 40));

        // Header
        JLabel logoIcon = new JLabel("");
        logoIcon.setFont(new Font("SansSerif", Font.PLAIN, 36));
        logoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel headerTitle = new JLabel("Create CineSeat Account");
        headerTitle.setFont(UITheme.FONT_HEADER_MED);
        headerTitle.setForeground(UITheme.COLOR_ACCENT);
        headerTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Join us for smart cinema ticketing and 3D seat preview");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Notification panel
        notificationPanel = new NotificationPanel();
        notificationPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        notificationPanel.setMaximumSize(new Dimension(420, 45));

        // Form Card Panel
        JPanel cardPanel = UITheme.createCardPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(new EmptyBorder(20, 22, 20, 22));
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.setMaximumSize(new Dimension(420, 420));

        fullNameField = UITheme.createTextField(20);
        emailField = UITheme.createTextField(20);
        usernameField = UITheme.createTextField(20);
        passwordField = UITheme.createPasswordField(20);
        confirmPasswordField = UITheme.createPasswordField(20);

        addFormField(cardPanel, "Full Name", fullNameField);
        addFormField(cardPanel, "Email Address", emailField);
        addFormField(cardPanel, "Username", usernameField);
        addFormField(cardPanel, "Password (min 6 chars)", passwordField);
        addFormField(cardPanel, "Confirm Password", confirmPasswordField);

        registerButton = UITheme.createAccentButton("Create Account");
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerButton.addActionListener(e -> performRegister());

        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(registerButton);

        // Footer / Back to Login
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        footerPanel.setOpaque(false);
        JLabel existingLabel = new JLabel("Already have an account?");
        existingLabel.setFont(UITheme.FONT_BODY);
        existingLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        backToLoginButton = new JButton("Back to Sign In");
        backToLoginButton.setFont(UITheme.FONT_BODY_BOLD);
        backToLoginButton.setForeground(UITheme.COLOR_ACCENT);
        backToLoginButton.setContentAreaFilled(false);
        backToLoginButton.setBorderPainted(false);
        backToLoginButton.setFocusPainted(false);
        backToLoginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backToLoginButton.addActionListener(e -> openLoginFrame());

        footerPanel.add(existingLabel);
        footerPanel.add(backToLoginButton);

        rootPanel.add(logoIcon);
        rootPanel.add(headerTitle);
        rootPanel.add(Box.createVerticalStrut(2));
        rootPanel.add(subtitle);
        rootPanel.add(Box.createVerticalStrut(12));
        rootPanel.add(notificationPanel);
        rootPanel.add(Box.createVerticalStrut(10));
        rootPanel.add(cardPanel);
        rootPanel.add(Box.createVerticalStrut(16));
        rootPanel.add(footerPanel);

        add(rootPanel);
    }

    private void addFormField(JPanel parent, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_SMALL_BOLD);
        label.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        parent.add(label);
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
    }

    private void performRegister() {
        notificationPanel.clear();
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        registerButton.setEnabled(false);
        registerButton.setText("Creating account...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return authService.register(fullName, username, email, password, confirmPassword);
            }

            @Override
            protected void done() {
                registerButton.setEnabled(true);
                registerButton.setText("Create Account");
                try {
                    User user = get();
                    if (user != null) {
                        JOptionPane.showMessageDialog(RegisterFrame.this,
                                "Account created successfully! Welcome to CineSeat, " + user.getFullName(),
                                "Registration Success", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        SwingUtilities.invokeLater(() -> {
                            DashboardFrame dashboard = new DashboardFrame(user);
                            dashboard.setVisible(true);
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    notificationPanel.showMessage(cause.getMessage(), NotificationPanel.Type.ERROR);
                }
            }
        };
        worker.execute();
    }

    private void openLoginFrame() {
        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}

