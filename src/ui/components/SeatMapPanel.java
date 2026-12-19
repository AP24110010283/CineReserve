package ui.components;

import model.Seat;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 12x12 Interactive Auditorium Seating Chart (PRD §5.1).
 * Features curved screen header, tiered category sections (Premium, Regular, Economy),
 * row identifiers (A-L), central aisle spacing between seats 6 and 7, and status legend.
 */
public class SeatMapPanel extends JPanel {

    private final Map<Integer, SeatButton> buttonMap = new HashMap<>();
    private final List<Seat> selectedSeats = new ArrayList<>();
    private Consumer<List<Seat>> onSelectionChanged;
    private Consumer<Seat> onSeatHoverOrFocus;
    private final JPanel gridContainer;

    public SeatMapPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.COLOR_BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // 1. Curved Screen Banner at Top (PRD §5.1)
        JPanel screenBanner = createScreenBanner();
        add(screenBanner, BorderLayout.NORTH);

        // 2. Seating Grid Container
        gridContainer = new JPanel();
        gridContainer.setLayout(new BoxLayout(gridContainer, BoxLayout.Y_AXIS));
        gridContainer.setBackground(UITheme.COLOR_BG_MAIN);

        JScrollPane scrollPane = new JScrollPane(gridContainer);
        UITheme.styleScrollPane(scrollPane);
        add(scrollPane, BorderLayout.CENTER);

        // 3. Legend Panel at Bottom (PRD §5.2)
        JPanel legendPanel = createLegendPanel();
        add(legendPanel, BorderLayout.SOUTH);
    }

    public void setOnSelectionChanged(Consumer<List<Seat>> listener) {
        this.onSelectionChanged = listener;
    }

    public void setOnSeatHoverOrFocus(Consumer<Seat> listener) {
        this.onSeatHoverOrFocus = listener;
    }

    public List<Seat> getSelectedSeats() {
        return new ArrayList<>(selectedSeats);
    }

    public void setExternalSelection(List<Seat> external) {
        for (Seat s : selectedSeats) {
            SeatButton btn = buttonMap.get(s.getSeatId());
            if (btn != null && btn.getState() == SeatButton.State.SELECTED) {
                btn.setState(SeatButton.State.AVAILABLE);
            }
        }
        selectedSeats.clear();
        if (external != null) {
            for (Seat s : external) {
                SeatButton btn = buttonMap.get(s.getSeatId());
                if (btn != null && btn.getState() == SeatButton.State.AVAILABLE) {
                    btn.setState(SeatButton.State.SELECTED);
                    selectedSeats.add(s);
                }
            }
        }
    }

    public void clearSelection() {
        for (Seat s : selectedSeats) {
            SeatButton btn = buttonMap.get(s.getSeatId());
            if (btn != null && btn.getState() == SeatButton.State.SELECTED) {
                btn.setState(SeatButton.State.AVAILABLE);
            }
        }
        selectedSeats.clear();
        if (onSelectionChanged != null) {
            onSelectionChanged.accept(getSelectedSeats());
        }
    }

    public void populateSeats(List<Seat> seats) {
        gridContainer.removeAll();
        buttonMap.clear();
        selectedSeats.clear();

        if (seats == null || seats.isEmpty()) {
            gridContainer.revalidate();
            gridContainer.repaint();
            return;
        }

        // Group seats by Row Label ('A' through 'L')
        Map<String, List<Seat>> rowMap = new HashMap<>();
        String[] rowOrder = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"};
        for (Seat s : seats) {
            rowMap.computeIfAbsent(s.getRowLabel(), k -> new ArrayList<>()).add(s);
        }

        String currentCategory = "";

        for (String rowLabel : rowOrder) {
            List<Seat> rowSeats = rowMap.get(rowLabel);
            if (rowSeats == null) continue;

            rowSeats.sort((a, b) -> Integer.compare(a.getSeatNumber(), b.getSeatNumber()));

            // Category Divider Section
            String rowCat = rowSeats.get(0).getSeatCategory();
            if (!rowCat.equalsIgnoreCase(currentCategory)) {
                currentCategory = rowCat;
                gridContainer.add(Box.createVerticalStrut(10));
                gridContainer.add(createCategoryHeader(currentCategory, rowSeats.get(0).getPrice()));
                gridContainer.add(Box.createVerticalStrut(6));
            }

            // Build Row Panel (Left Row Label, Seats 1-6, Aisle gap, Seats 7-12, Right Row Label)
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 3));
            rowPanel.setOpaque(false);

            JLabel leftLabel = new JLabel(rowLabel, SwingConstants.CENTER);
            leftLabel.setPreferredSize(new Dimension(24, 34));
            leftLabel.setFont(UITheme.FONT_BODY_BOLD);
            leftLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);
            rowPanel.add(leftLabel);

            for (Seat seat : rowSeats) {
                // Central Aisle spacing after seat 6
                if (seat.getSeatNumber() == 7) {
                    rowPanel.add(Box.createHorizontalStrut(28)); // Aisle Walkway
                }

                SeatButton seatBtn = new SeatButton(
                        seat,
                        this::handleSeatClicked,
                        this::handleSeatHover
                );
                buttonMap.put(seat.getSeatId(), seatBtn);
                rowPanel.add(seatBtn);
            }

            JLabel rightLabel = new JLabel(rowLabel, SwingConstants.CENTER);
            rightLabel.setPreferredSize(new Dimension(24, 34));
            rightLabel.setFont(UITheme.FONT_BODY_BOLD);
            rightLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);
            rowPanel.add(rightLabel);

            gridContainer.add(rowPanel);
        }

        gridContainer.revalidate();
        gridContainer.repaint();
    }

    private void handleSeatClicked(SeatButton btn) {
        Seat seat = btn.getSeat();
        if (btn.getState() == SeatButton.State.AVAILABLE) {
            btn.setState(SeatButton.State.SELECTED);
            selectedSeats.add(seat);
        } else if (btn.getState() == SeatButton.State.SELECTED) {
            btn.setState(SeatButton.State.AVAILABLE);
            selectedSeats.remove(seat);
        }

        if (onSelectionChanged != null) {
            onSelectionChanged.accept(getSelectedSeats());
        }
        if (onSeatHoverOrFocus != null) {
            onSeatHoverOrFocus.accept(seat);
        }
    }

    private void handleSeatHover(Seat seat) {
        if (onSeatHoverOrFocus != null) {
            onSeatHoverOrFocus.accept(seat);
        }
    }

    private JPanel createCategoryHeader(String category, double price) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(category.toUpperCase() + "  —  ₹" + Math.round(price));
        l.setFont(UITheme.FONT_SMALL_BOLD);
        l.setForeground(UITheme.COLOR_ACCENT);
        p.add(l);
        return p;
    }

    private JPanel createScreenBanner() {
        JPanel banner = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Curved Cinema Screen Arc
                g2.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(UITheme.COLOR_ACCENT);
                g2.drawArc(w / 4, 6, w / 2, 34, 18, 144);

                // Glow effect below screen
                GradientPaint glow = new GradientPaint(
                        w / 2f, 10, new Color(0xE5, 0xB9, 0x4B, 50),
                        w / 2f, h, new Color(0x10, 0x11, 0x16, 0)
                );
                g2.setPaint(glow);
                g2.fillRect(w / 4, 10, w / 2, h - 10);

                // Label
                g2.setFont(UITheme.FONT_SMALL_BOLD);
                g2.setColor(UITheme.COLOR_TEXT_PRIMARY);
                String label = "C I N E M A   S C R E E N";
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(label)) / 2;
                g2.drawString(label, tx, 34);

                g2.dispose();
            }
        };
        banner.setPreferredSize(new Dimension(0, 48));
        banner.setOpaque(false);
        return banner;
    }

    private JPanel createLegendPanel() {
        JPanel legend = UITheme.createCardPanel();
        legend.setLayout(new FlowLayout(FlowLayout.CENTER, 18, 8));
        legend.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        legend.add(createLegendItem(UITheme.COLOR_SEAT_AVAILABLE, "Available"));
        legend.add(createLegendItem(UITheme.COLOR_SEAT_SELECTED, "Selected"));
        legend.add(createLegendItem(UITheme.COLOR_SEAT_BOOKED, "Already Booked"));
        legend.add(createLegendItem(UITheme.COLOR_SEAT_DISABLED, "Unavailable"));

        return legend;
    }

    private JPanel createLegendItem(Color color, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setOpaque(false);

        JPanel colorBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.setColor(Color.WHITE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 4, 4);
                g2.dispose();
            }
        };
        colorBox.setPreferredSize(new Dimension(14, 14));
        colorBox.setOpaque(false);

        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_SMALL);
        label.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        item.add(colorBox);
        item.add(label);
        return item;
    }
}

