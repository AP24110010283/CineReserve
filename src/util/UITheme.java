package util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * CineSeat Design System: Dark Cinematic Aesthetic.
 * Colors and typography conforming strictly to PRD Section 11.2.
 */
public class UITheme {

    // 1. Mandatory Color Palette (PRD §11.2)
    public static final Color COLOR_BG_MAIN       = new Color(0x0D, 0x10, 0x17); // #101116
    public static final Color COLOR_BG_SECONDARY  = new Color(0x15, 0x19, 0x23); // #191B24
    public static final Color COLOR_CARD          = new Color(0x1B, 0x20, 0x2B); // #222530
    public static final Color COLOR_CARD_HOVER    = new Color(0x2A, 0x2F, 0x3E);
    public static final Color COLOR_ACCENT        = new Color(0xED, 0xBD, 0x74); // #E5B94B (Gold/Amber)
    public static final Color COLOR_ACCENT_HOVER  = new Color(0xF5, 0xCB, 0x62);
    public static final Color COLOR_TEXT_PRIMARY  = new Color(0xF4, 0xF1, 0xEB); // #FFFFFF
    public static final Color COLOR_TEXT_SECONDARY= new Color(0xA5, 0xA7, 0xB0); // #A5A7B0
    public static final Color COLOR_TEXT_MUTED    = new Color(0x71, 0x75, 0x82);
    public static final Color COLOR_BORDER        = new Color(0x2F, 0x34, 0x44);

    // Seat Status Colors (PRD §5.2 & §11.2)
    public static final Color COLOR_SEAT_AVAILABLE= new Color(0x38, 0xB5, 0x6A); // #38B56A (Green)
    public static final Color COLOR_SEAT_SELECTED = new Color(0x36, 0x8B, 0xFF); // #368BFF (Blue)
    public static final Color COLOR_SEAT_BOOKED   = new Color(0xE0, 0x52, 0x52); // #E05252 (Red)
    public static final Color COLOR_SEAT_DISABLED = new Color(0x66, 0x6A, 0x75); // #666A75 (Grey)

    // Typography
    public static final Font FONT_HEADER_LARGE = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font FONT_HEADER_MED   = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADER_SMALL = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY_LARGE   = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY         = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD    = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL        = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD   = new Font("Segoe UI", Font.BOLD, 11);

    /**
     * Creates an accent styled button with gold background, dark text, and rounded corners.
     */
    public static JButton createAccentButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) {
                    g2.setColor(COLOR_BORDER);
                } else if (getModel().isPressed()) {
                    g2.setColor(COLOR_ACCENT.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(COLOR_ACCENT_HOVER);
                } else {
                    g2.setColor(getBackground());
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setBackground(COLOR_CARD);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(COLOR_ACCENT);
        btn.setForeground(new Color(0x0D, 0x10, 0x17));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    /**
     * Creates a secondary outline/dark styled button.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) {
                    g2.setColor(COLOR_BORDER);
                } else if (getModel().isPressed()) {
                    g2.setColor(COLOR_CARD.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(COLOR_CARD_HOVER);
                } else {
                    g2.setColor(getBackground());
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(COLOR_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setBackground(COLOR_CARD);
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(COLOR_TEXT_PRIMARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    /**
     * Creates a styled text input field matching the dark theme.
     */
    public static JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        styleTextInput(tf);
        return tf;
    }

    /**
     * Creates a styled password input field matching the dark theme.
     */
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        styleTextInput(pf);
        return pf;
    }

    private static void styleTextInput(JTextField field) {
        field.setBackground(COLOR_BG_SECONDARY);
        field.setForeground(COLOR_TEXT_PRIMARY);
        field.setCaretColor(COLOR_ACCENT);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    /**
     * Creates a rounded card panel with custom background and subtle border.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(COLOR_BORDER);
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    /**
     * Styles standard scrollbars with a sleek dark track and thumb.
     */
    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.getViewport().setBackground(COLOR_BG_MAIN);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setBackground(COLOR_BG_MAIN);
        for (JScrollBar bar : new JScrollBar[]{scrollPane.getVerticalScrollBar(), scrollPane.getHorizontalScrollBar()}) {
            bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
                @Override protected void configureScrollBarColors() {
                    thumbColor = COLOR_BORDER;
                    trackColor = COLOR_BG_MAIN;
                }
                @Override protected JButton createDecreaseButton(int orientation) { return emptyArrow(); }
                @Override protected JButton createIncreaseButton(int orientation) { return emptyArrow(); }
                private JButton emptyArrow() {
                    JButton b = new JButton();
                    b.setPreferredSize(new Dimension(0, 0));
                    return b;
                }
            });
            bar.setPreferredSize(new Dimension(10, 10));
        }
    }
}

