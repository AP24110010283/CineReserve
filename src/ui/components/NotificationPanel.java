package ui.components;

import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Reusable notification and toast banner for feedback and error messaging.
 */
public class NotificationPanel extends JPanel {

    public enum Type {
        SUCCESS(UITheme.COLOR_SEAT_AVAILABLE, "✓"),
        ERROR(UITheme.COLOR_SEAT_BOOKED, "⚠"),
        INFO(UITheme.COLOR_SEAT_SELECTED, "ℹ");

        final Color color;
        final String symbol;

        Type(Color color, String symbol) {
            this.color = color;
            this.symbol = symbol;
        }
    }

    private final JLabel messageLabel;
    private final JLabel iconLabel;
    private Type currentType = Type.INFO;

    public NotificationPanel() {
        setLayout(new BorderLayout(10, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 14, 8, 14));
        setVisible(false);

        iconLabel = new JLabel();
        iconLabel.setFont(new Font("SansSerif", Font.BOLD, 15));

        messageLabel = new JLabel();
        messageLabel.setFont(UITheme.FONT_BODY);

        add(iconLabel, BorderLayout.WEST);
        add(messageLabel, BorderLayout.CENTER);
    }

    public void showMessage(String text, Type type) {
        this.currentType = type;
        iconLabel.setText(type.symbol);
        iconLabel.setForeground(type.color);
        messageLabel.setText(text);
        messageLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        setVisible(true);
        revalidate();
        repaint();
    }

    public void clear() {
        setVisible(false);
        messageLabel.setText("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (!isVisible()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Semi-transparent background with border in type color
        Color bgColor = new Color(currentType.color.getRed(), currentType.color.getGreen(), currentType.color.getBlue(), 35);
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

        g2.setColor(new Color(currentType.color.getRed(), currentType.color.getGreen(), currentType.color.getBlue(), 160));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

        g2.dispose();
        super.paintComponent(g);
    }
}

