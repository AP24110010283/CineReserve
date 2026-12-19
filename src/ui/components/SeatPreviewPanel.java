package ui.components;

import model.Screen;
import model.Seat;
import service.SeatPreviewService;
import service.SeatPreviewService.SeatTelemetry;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.GeneralPath;
import java.awt.geom.QuadCurve2D;

/**
 * Signature Feature (PRD Section 6): Dynamic Java2D First-Person Seat-View Simulator.
 * Computes geometric optics and renders both First-Person 3D Perspective and
 * 2D Auditorium Overview modes in real time based on actual seat coordinates.
 */
public class SeatPreviewPanel extends JPanel {

    public enum ViewMode {
        FIRST_PERSON_VIEW,
        AUDITORIUM_OVERVIEW
    }

    private final SeatPreviewService previewService;
    private Seat activeSeat;
    private Screen activeScreen;
    private ViewMode currentMode = ViewMode.FIRST_PERSON_VIEW;
    private final String movieTitle;

    // Telemetry labels
    private final JLabel seatCodeLabel;
    private final JLabel distanceLabel;
    private final JLabel fovLabel;
    private final JLabel angleLabel;
    private final JLabel vertAngleLabel;
    private final JButton modeToggleButton;

    public SeatPreviewPanel(String movieTitle) {
        this.previewService = new SeatPreviewService();
        this.movieTitle = movieTitle != null ? movieTitle : "Now Screening";
        this.activeScreen = new Screen(1, 1, "Audi 1", 12, 12, 16.0, 7.0, 22.0);

        setLayout(new BorderLayout(0, 10));
        setBackground(UITheme.COLOR_BG_SECONDARY);
        setBorder(new EmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(380, 0));

        // 1. Header with Title and Mode Toggle Button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel headerTitle = new JLabel("Seat-View Simulator");
        headerTitle.setFont(UITheme.FONT_HEADER_SMALL);
        headerTitle.setForeground(UITheme.COLOR_ACCENT);

        modeToggleButton = UITheme.createSecondaryButton("Switch to 2D Overview");
        modeToggleButton.setFont(UITheme.FONT_SMALL_BOLD);
        modeToggleButton.setBorder(new EmptyBorder(6, 10, 6, 10));
        modeToggleButton.addActionListener(e -> toggleViewMode());

        headerPanel.add(headerTitle, BorderLayout.WEST);
        headerPanel.add(modeToggleButton, BorderLayout.EAST);

        // 2. Central Java2D Canvas
        JPanel canvasPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                if (currentMode == ViewMode.FIRST_PERSON_VIEW) {
                    renderFirstPersonView(g2, w, h);
                } else {
                    renderAuditoriumOverview(g2, w, h);
                }

                // Canvas Border
                g2.setColor(UITheme.COLOR_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);

                g2.dispose();
            }
        };
        canvasPanel.setBackground(new Color(0x0A, 0x0C, 0x10));
        canvasPanel.setOpaque(true);

        // 3. Telemetry HUD Panel (PRD §6.1 & §6.3)
        JPanel telemetryPanel = UITheme.createCardPanel();
        telemetryPanel.setLayout(new GridLayout(3, 2, 8, 4));
        telemetryPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        seatCodeLabel = createTelemetryLabel("Seat: None");
        distanceLabel = createTelemetryLabel("Distance: —");
        fovLabel = createTelemetryLabel("Field of View: —");
        angleLabel = createTelemetryLabel("Angle θ: —");
        vertAngleLabel = createTelemetryLabel("Vertical: —");
        JLabel modeLabel = createTelemetryLabel("Mode: First-Person 3D");

        telemetryPanel.add(seatCodeLabel);
        telemetryPanel.add(distanceLabel);
        telemetryPanel.add(fovLabel);
        telemetryPanel.add(angleLabel);
        telemetryPanel.add(vertAngleLabel);
        telemetryPanel.add(modeLabel);

        add(headerPanel, BorderLayout.NORTH);
        add(canvasPanel, BorderLayout.CENTER);
        add(telemetryPanel, BorderLayout.SOUTH);
    }

    private JLabel createTelemetryLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        return l;
    }

    public void updatePreview(Seat seat, Screen screen) {
        this.activeSeat = seat;
        if (screen != null) {
            this.activeScreen = screen;
        }

        if (seat != null) {
            SeatTelemetry tel = previewService.calculateTelemetry(seat, activeScreen);
            seatCodeLabel.setText("Seat: " + tel.seatCode + " (" + tel.category + ")");
            distanceLabel.setText("Distance: " + tel.distance + " m");
            fovLabel.setText("FOV: " + tel.fieldOfViewDeg + "°");
            angleLabel.setText("Angle θ: " + (tel.horizontalAngleDeg >= 0 ? "+" : "") + tel.horizontalAngleDeg + "°");
            vertAngleLabel.setText("Vertical: " + tel.verticalAngleDeg + "°");
        } else {
            seatCodeLabel.setText("Seat: None");
            distanceLabel.setText("Distance: —");
            fovLabel.setText("FOV: —");
            angleLabel.setText("Angle θ: —");
            vertAngleLabel.setText("Vertical: —");
        }
        repaint();
    }

    private void toggleViewMode() {
        if (currentMode == ViewMode.FIRST_PERSON_VIEW) {
            currentMode = ViewMode.AUDITORIUM_OVERVIEW;
            modeToggleButton.setText("Switch to 3D View");
        } else {
            currentMode = ViewMode.FIRST_PERSON_VIEW;
            modeToggleButton.setText("Switch to 2D Overview");
        }
        repaint();
    }

    // =========================================================================
    // 1. FIRST-PERSON VIEW RENDERING (PRD §6.4)
    // =========================================================================
    private void renderFirstPersonView(Graphics2D g2, int w, int h) {
        // Dark theater hall background
        g2.setColor(new Color(0x0C, 0x0E, 0x14));
        g2.fillRect(0, 0, w, h);

        if (activeSeat == null) {
            g2.setColor(UITheme.COLOR_TEXT_MUTED);
            g2.setFont(UITheme.FONT_BODY);
            String msg = "Select or hover a seat on the map to preview screen view";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            return;
        }

        SeatTelemetry tel = previewService.calculateTelemetry(activeSeat, activeScreen);

        // Perspective Horizon
        int horizonY = (int) (h * 0.44);

        // Draw Theater Floor with Perspective Vanishing Lines
        g2.setColor(new Color(0x13, 0x16, 0x22));
        g2.fillRect(0, horizonY, w, h - horizonY);

        // Floor perspective lines
        g2.setColor(new Color(255, 255, 255, 12));
        g2.setStroke(new BasicStroke(1.0f));
        int vanishX = (int) (w * 0.5 - (tel.xCoord * 12.0));
        for (int fx = -100; fx <= w + 100; fx += 40) {
            g2.drawLine(vanishX, horizonY, fx, h);
        }

        // Screen apparent geometry calculations based on distance and lateral offset
        double focalLength = 11.0;
        double depth = Math.max(4.0, tel.yCoord);
        double apparentScale = focalLength / depth;

        // Base screen dimensions on canvas
        int baseWidth = (int) (activeScreen.getScreenWidth() * apparentScale * 24);
        int baseHeight = (int) (activeScreen.getScreenHeight() * apparentScale * 24);

        // Horizontal shift on canvas (when viewer sits on left, screen appears shifted right)
        int centerX = (int) (w * 0.5 - (tel.xCoord * apparentScale * 26));
        int centerY = (int) (horizonY - (baseHeight * 0.25));

        // Trapezoidal perspective distortion (keystone effect from viewer offset)
        double leftDist = Math.sqrt(Math.pow(tel.xCoord + activeScreen.getScreenWidth() / 2, 2) + depth * depth);
        double rightDist = Math.sqrt(Math.pow(tel.xCoord - activeScreen.getScreenWidth() / 2, 2) + depth * depth);

        int leftH = (int) (activeScreen.getScreenHeight() * (focalLength / leftDist) * 24);
        int rightH = (int) (activeScreen.getScreenHeight() * (focalLength / rightDist) * 24);

        int leftX = centerX - baseWidth / 2;
        int rightX = centerX + baseWidth / 2;

        int topYLeft = centerY - leftH / 2;
        int bottomYLeft = centerY + leftH / 2;
        int topYRight = centerY - rightH / 2;
        int bottomYRight = centerY + rightH / 2;

        // Cinema Screen Glow Effect
        RadialGradientPaint screenGlow = new RadialGradientPaint(
                centerX, centerY, (float) Math.max(baseWidth, baseHeight),
                new float[]{0.0f, 0.6f, 1.0f},
                new Color[]{new Color(0xE5, 0xB9, 0x4B, 90), new Color(0x36, 0x8B, 0xFF, 40), new Color(0, 0, 0, 0)}
        );
        g2.setPaint(screenGlow);
        g2.fillRect(0, 0, w, h);

        // Cinema Screen Curved/Trapezoidal Frame
        GeneralPath screenPath = new GeneralPath();
        screenPath.moveTo(leftX, topYLeft);
        // Slightly curved top edge simulating curved IMAX screen
        screenPath.quadTo(centerX, centerY - (leftH + rightH) / 4 - 6, rightX, topYRight);
        screenPath.lineTo(rightX, bottomYRight);
        screenPath.quadTo(centerX, centerY + (leftH + rightH) / 4 + 6, leftX, bottomYLeft);
        screenPath.closePath();

        // Screen Surface Fill (Cinematic Gradient)
        GradientPaint surfacePaint = new GradientPaint(
                leftX, topYLeft, new Color(0x18, 0x22, 0x38),
                rightX, bottomYRight, new Color(0x28, 0x1A, 0x28)
        );
        g2.setPaint(surfacePaint);
        g2.fill(screenPath);

        // Screen Bezel Border
        g2.setColor(new Color(0xE5, 0xB9, 0x4B));
        g2.setStroke(new BasicStroke(2.5f));
        g2.draw(screenPath);

        // Movie Preview Content on Screen
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, (int) (18 * apparentScale))));
        FontMetrics fm = g2.getFontMetrics();
        int titleX = centerX - (fm.stringWidth(movieTitle) / 2);
        int titleY = centerY + 4;
        g2.drawString(movieTitle, titleX, titleY);

        g2.setFont(UITheme.FONT_SMALL);
        String aspectText = "IMAX 1.90:1 • " + activeScreen.getScreenName();
        FontMetrics fm2 = g2.getFontMetrics();
        g2.drawString(aspectText, centerX - (fm2.stringWidth(aspectText) / 2), titleY + 18);

        // Front Rows Silhouette (Viewer chair reference)
        renderForegroundSeatSilhouettes(g2, w, h, tel.yCoord);
    }

    private void renderForegroundSeatSilhouettes(Graphics2D g2, int w, int h, double seatDepth) {
        g2.setColor(new Color(0x06, 0x07, 0x0A));
        int silhouetteY = h - 35;
        g2.fillRoundRect(w / 4, silhouetteY, w / 2, 40, 16, 16);

        // Armrests
        g2.setColor(new Color(0x10, 0x12, 0x18));
        g2.fillRoundRect(w / 4 - 8, silhouetteY + 8, 12, 28, 6, 6);
        g2.fillRoundRect(w * 3 / 4 - 4, silhouetteY + 8, 12, 28, 6, 6);

        // Subtle seat tag
        g2.setColor(new Color(255, 255, 255, 60));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        String text = "Viewing from " + (activeSeat != null ? activeSeat.getSeatCode() : "Seat");
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (w - fm.stringWidth(text)) / 2, h - 14);
    }

    // =========================================================================
    // 2. AUDITORIUM OVERVIEW RENDERING (PRD §6.4)
    // =========================================================================
    private void renderAuditoriumOverview(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(0x0D, 0x0F, 0x15));
        g2.fillRect(0, 0, w, h);

        int pad = 24;
        int plotW = w - (pad * 2);
        int plotH = h - (pad * 2);

        // Screen at Top of Overview
        int screenCanvasW = (int) (plotW * 0.7);
        int screenX = pad + (plotW - screenCanvasW) / 2;
        int screenY = pad + 15;

        g2.setColor(UITheme.COLOR_ACCENT);
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(screenX, screenY - 10, screenCanvasW, 30, 20, 140);

        g2.setColor(UITheme.COLOR_TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_SMALL_BOLD);
        String screenLabel = "SCREEN (" + activeScreen.getScreenWidth() + "m)";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(screenLabel, pad + (plotW - fm.stringWidth(screenLabel)) / 2, screenY + 22);

        // Seating Bounds grid representation
        int rowsTopY = screenY + 45;
        int rowsBottomY = pad + plotH - 30;

        // Draw Row Lines (A to L)
        g2.setColor(new Color(255, 255, 255, 20));
        g2.setStroke(new BasicStroke(1.0f));
        int totalRows = 12;
        for (int r = 0; r < totalRows; r++) {
            int ry = rowsTopY + (int) ((r / 11.0) * (rowsBottomY - rowsTopY));
            g2.drawLine(pad + 20, ry, pad + plotW - 20, ry);
        }

        if (activeSeat == null) {
            g2.setColor(UITheme.COLOR_TEXT_MUTED);
            g2.setFont(UITheme.FONT_BODY);
            String msg = "Select a seat on the seating chart to view raycast";
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(msg, (w - fm2.stringWidth(msg)) / 2, h / 2);
            return;
        }

        // Map Seat Coordinate (-4.6 to +4.6) -> canvas X, and (5.0 to 18.2) -> canvas Y
        double normX = (activeSeat.getXCoordinate() + 5.0) / 10.0; // 0.0 to 1.0
        double normY = (activeSeat.getYCoordinate() - 4.5) / 14.0; // 0.0 to 1.0

        int viewerX = pad + 25 + (int) (normX * (plotW - 50));
        int viewerY = rowsTopY + (int) (normY * (rowsBottomY - rowsTopY));

        // Sightlines from selected seat to left, center, and right edges of screen
        int screenLeftX = screenX + 10;
        int screenRightX = screenX + screenCanvasW - 10;
        int screenCenterX = screenX + screenCanvasW / 2;

        // Viewing Frustum / Cone
        GeneralPath cone = new GeneralPath();
        cone.moveTo(viewerX, viewerY);
        cone.lineTo(screenLeftX, screenY + 6);
        cone.lineTo(screenRightX, screenY + 6);
        cone.closePath();

        g2.setColor(new Color(0x36, 0x8B, 0xFF, 40));
        g2.fill(cone);

        // Frustum ray lines
        g2.setColor(new Color(0x36, 0x8B, 0xFF, 180));
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{4, 4}, 0));
        g2.drawLine(viewerX, viewerY, screenLeftX, screenY + 6);
        g2.drawLine(viewerX, viewerY, screenRightX, screenY + 6);

        // Center line of sight (θ angle)
        g2.setColor(UITheme.COLOR_ACCENT);
        g2.drawLine(viewerX, viewerY, screenCenterX, screenY + 6);

        // Selected Seat Dot Marker
        g2.setColor(UITheme.COLOR_SEAT_SELECTED);
        g2.fillOval(viewerX - 7, viewerY - 7, 14, 14);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.0f));
        g2.drawOval(viewerX - 7, viewerY - 7, 14, 14);

        // Seat Tag Bubble
        g2.setColor(Color.BLACK);
        g2.fillRect(viewerX + 10, viewerY - 10, 48, 18);
        g2.setColor(UITheme.COLOR_ACCENT);
        g2.drawRect(viewerX + 10, viewerY - 10, 48, 18);
        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.FONT_SMALL_BOLD);
        g2.drawString(activeSeat.getSeatCode(), viewerX + 14, viewerY + 3);
    }
}

