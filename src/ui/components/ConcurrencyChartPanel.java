package ui.components;

import concurrency.SimulationResult;
import util.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Custom Java2D Bar Chart visualizing concurrency experiment telemetry (PRD §9.3).
 * Compares successful requests, failed requests, and duplicate claims.
 */
public class ConcurrencyChartPanel extends JPanel {

    private SimulationResult result;

    public ConcurrencyChartPanel() {
        setBackground(UITheme.COLOR_CARD);
        setPreferredSize(new Dimension(340, 220));
        setMinimumSize(new Dimension(280, 180));
    }

    public void updateResult(SimulationResult result) {
        this.result = result;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Background & border
        g2.setColor(UITheme.COLOR_CARD);
        g2.fillRoundRect(0, 0, w, h, 14, 14);
        g2.setColor(UITheme.COLOR_BORDER);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

        if (result == null) {
            g2.setColor(UITheme.COLOR_TEXT_MUTED);
            g2.setFont(UITheme.FONT_BODY);
            String msg = "Run a simulation above to view live metrics chart";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int total = Math.max(1, result.getTotalRequests());
        int success = result.getSuccessfulClaims();
        int failed = result.getFailedClaims();
        int duplicates = result.getDuplicateClaims();

        // Chart Title
        g2.setColor(UITheme.COLOR_TEXT_PRIMARY);
        g2.setFont(UITheme.FONT_HEADER_SMALL);
        String title = "Request Outcome Breakdown (" + total + " Threads)";
        g2.drawString(title, 18, 24);

        // Plot Area Dimensions
        int plotX = 30;
        int plotY = 45;
        int plotW = w - 60;
        int plotH = h - 90;
        int baseY = plotY + plotH;

        // Baseline
        g2.setColor(UITheme.COLOR_BORDER);
        g2.drawLine(plotX, baseY, plotX + plotW, baseY);

        // Three categories: Success, Failed, Duplicate Claims
        int barCount = 3;
        int barSlotWidth = plotW / barCount;
        int barWidth = Math.min(50, barSlotWidth - 24);

        int[] values = {success, failed, duplicates};
        String[] labels = {"Success", "Failed", "Duplicates"};
        Color[] colors = {
                UITheme.COLOR_SEAT_AVAILABLE,
                UITheme.COLOR_SEAT_BOOKED,
                duplicates > 0 ? new Color(0xFF, 0x98, 0x00) : UITheme.COLOR_SEAT_DISABLED
        };

        int maxVal = Math.max(total, 1);

        for (int i = 0; i < barCount; i++) {
            int val = values[i];
            int barH = (int) (((double) val / maxVal) * (plotH - 20));
            int bx = plotX + (i * barSlotWidth) + (barSlotWidth - barWidth) / 2;
            int by = baseY - barH;

            // Bar Column
            g2.setColor(colors[i]);
            g2.fillRoundRect(bx, by, barWidth, barH, 6, 6);

            // Bar value above
            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.FONT_SMALL_BOLD);
            String valStr = String.valueOf(val);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(valStr, bx + (barWidth - fm.stringWidth(valStr)) / 2, by - 5);

            // Category Label below baseline
            g2.setColor(UITheme.COLOR_TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_SMALL);
            FontMetrics fmLbl = g2.getFontMetrics();
            g2.drawString(labels[i], bx + (barWidth - fmLbl.stringWidth(labels[i])) / 2, baseY + 18);
        }

        // Status Banner footer
        int bannerY = h - 22;
        if (duplicates > 0) {
            g2.setColor(UITheme.COLOR_SEAT_BOOKED);
            g2.setFont(UITheme.FONT_SMALL_BOLD);
            String raceMsg = "⚠ RACE CONDITION: " + duplicates + " duplicate claim(s) detected!";
            g2.drawString(raceMsg, 20, bannerY);
        } else {
            g2.setColor(UITheme.COLOR_SEAT_AVAILABLE);
            g2.setFont(UITheme.FONT_SMALL_BOLD);
            String safeMsg = "✓ SYNCHRONIZATION INTEGRITY: 0 Duplicate Claims";
            g2.drawString(safeMsg, 20, bannerY);
        }

        g2.dispose();
    }
}

