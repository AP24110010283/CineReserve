package ui.components;

import model.Seat;
import util.PriceUtil;
import util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * Individual interactive cinema seat component conforming to PRD §5.2 color conventions:
 * - Available: Green (#38B56A)
 * - Selected: Blue (#368BFF)
 * - Already Booked: Red (#E05252)
 * - Disabled: Grey (#666A75)
 */
public class SeatButton extends JComponent {

    public enum State {
        AVAILABLE,
        SELECTED,
        BOOKED,
        DISABLED
    }

    private final Seat seat;
    private State state;
    private boolean isHovered = false;
    private final Consumer<SeatButton> onToggleSelection;
    private final Consumer<Seat> onHoverOrFocus;

    public SeatButton(Seat seat, Consumer<SeatButton> onToggleSelection, Consumer<Seat> onHoverOrFocus) {
        this.seat = seat;
        this.onToggleSelection = onToggleSelection;
        this.onHoverOrFocus = onHoverOrFocus;

        if (!seat.isAvailable()) {
            this.state = State.BOOKED;
        } else {
            this.state = State.AVAILABLE;
        }

        setPreferredSize(new Dimension(38, 36));
        setMinimumSize(new Dimension(32, 30));
        setMaximumSize(new Dimension(44, 40));
        setCursor(state == State.BOOKED || state == State.DISABLED ? Cursor.getDefaultCursor() : new Cursor(Cursor.HAND_CURSOR));
        updateTooltip();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isEnabled()) return;
                if (state == State.AVAILABLE || state == State.SELECTED) {
                    if (onToggleSelection != null) {
                        onToggleSelection.accept(SeatButton.this);
                    }
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                if (onHoverOrFocus != null) {
                    onHoverOrFocus.accept(seat);
                }
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
        });
    }

    public Seat getSeat() {
        return seat;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
        setCursor(state == State.BOOKED || state == State.DISABLED ? Cursor.getDefaultCursor() : new Cursor(Cursor.HAND_CURSOR));
        updateTooltip();
        repaint();
    }

    public boolean isSelected() {
        return state == State.SELECTED;
    }

    private void updateTooltip() {
        String statusText;
        switch (state) {
            case AVAILABLE -> statusText = "Available";
            case SELECTED -> statusText = "Selected";
            case BOOKED -> statusText = "Already Booked";
            case DISABLED -> statusText = "Unavailable";
            default -> statusText = "";
        }
        setToolTipText(seat.getSeatCode() + " • " + seat.getSeatCategory() + " (" +
                PriceUtil.formatPrice(seat.getPrice()) + ") - " + statusText);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        Color baseColor;
        switch (state) {
            case AVAILABLE -> baseColor = UITheme.COLOR_SEAT_AVAILABLE;
            case SELECTED  -> baseColor = UITheme.COLOR_SEAT_SELECTED;
            case BOOKED    -> baseColor = UITheme.COLOR_SEAT_BOOKED;
            case DISABLED  -> baseColor = UITheme.COLOR_SEAT_DISABLED;
            default        -> baseColor = UITheme.COLOR_SEAT_AVAILABLE;
        }

        if (isHovered && (state == State.AVAILABLE || state == State.SELECTED)) {
            baseColor = baseColor.brighter();
        }

        // Draw stylized cinema seat geometry:
        // 1. Backrest (rounded top rectangle)
        int pad = 3;
        int seatW = w - (pad * 2);
        int seatH = h - (pad * 2);

        // Seat base cushion
        g2.setColor(baseColor);
        g2.fillRoundRect(pad, pad + 6, seatW, seatH - 6, 8, 8);

        // Seat backrest
        Color backrestColor = new Color(
                Math.max(0, baseColor.getRed() - 25),
                Math.max(0, baseColor.getGreen() - 25),
                Math.max(0, baseColor.getBlue() - 25)
        );
        g2.setColor(backrestColor);
        g2.fillRoundRect(pad + 2, pad, seatW - 4, 12, 6, 6);

        // Outline / border
        if (state == State.SELECTED) {
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.8f));
        } else if (isHovered) {
            g2.setColor(UITheme.COLOR_ACCENT);
            g2.setStroke(new BasicStroke(1.5f));
        } else {
            g2.setColor(new Color(0, 0, 0, 80));
            g2.setStroke(new BasicStroke(1.0f));
        }
        g2.drawRoundRect(pad, pad + 4, seatW, seatH - 4, 8, 8);

        // Seat Number Label
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        String numText = String.valueOf(seat.getSeatNumber());
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(numText)) / 2;
        int ty = pad + 18;
        g2.drawString(numText, tx, ty);

        g2.dispose();
    }
}

