package ui;

import concurrency.BookingSimulator;
import concurrency.SimulationResult;
import service.BookingService;
import ui.components.ConcurrencyChartPanel;
import ui.components.NotificationPanel;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Screen 9.1: Concurrency Lab - Race Condition Simulator.
 * Demonstrates thread contention, race conditions in unsynchronized execution,
 * and duplicate-claim prevention through atomic synchronization (PRD Section 9).
 */
public class ConcurrencyLabFrame extends JPanel {

    private final BookingService bookingService;
    private final BookingSimulator simulator;

    // Controls
    private final JSpinner threadSpinner;
    private final JComboBox<String> seatCombo;
    private final JRadioButton unsynchronizedRadio;
    private final JRadioButton synchronizedRadio;
    private final JButton runButton;
    private final JButton resetButton;

    // Results components
    private final JLabel totalReqLabel;
    private final JLabel successLabel;
    private final JLabel failedLabel;
    private final JLabel duplicateLabel;
    private final JLabel durationLabel;
    private final JLabel outcomeExplanationLabel;
    private final ConcurrencyChartPanel chartPanel;
    private final JTextArea logArea;

    public ConcurrencyLabFrame() {
        this.bookingService = new BookingService();
        this.simulator = bookingService.getSimulator();

        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.COLOR_BG_MAIN);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // 1. Header Section
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Concurrency Lab - Race Condition Simulator");
        titleLabel.setFont(UITheme.FONT_HEADER_LARGE);
        titleLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        JLabel subLabel = new JLabel("Demonstrating multithreaded contention, race conditions, and synchronization integrity (PRD §9)");
        subLabel.setFont(UITheme.FONT_BODY);
        subLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subLabel, BorderLayout.SOUTH);

        // 2. Simulation Controls Card (PRD §9.1)
        JPanel controlsCard = UITheme.createCardPanel();
        controlsCard.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 12));
        controlsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

        // Concurrent Threads Spinner
        JLabel threadLabel = new JLabel("Concurrent Users:");
        threadLabel.setFont(UITheme.FONT_BODY_BOLD);
        threadLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(10, 2, 50, 1);
        threadSpinner = new JSpinner(spinnerModel);
        threadSpinner.setFont(UITheme.FONT_BODY_BOLD);
        threadSpinner.setPreferredSize(new Dimension(65, 34));

        // Target Seat Selector
        JLabel seatLabel = new JLabel("Target Seat:");
        seatLabel.setFont(UITheme.FONT_BODY_BOLD);
        seatLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        seatCombo = new JComboBox<>(new String[]{"G8 (Regular)", "A1 (Premium)", "D5 (Regular)", "L12 (Economy)"});
        seatCombo.setBackground(UITheme.COLOR_BG_SECONDARY);
        seatCombo.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        seatCombo.setFont(UITheme.FONT_BODY);
        seatCombo.setPreferredSize(new Dimension(135, 34));

        // Execution Mode Radio Buttons
        JLabel modeLabel = new JLabel("Mode:");
        modeLabel.setFont(UITheme.FONT_BODY_BOLD);
        modeLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        unsynchronizedRadio = new JRadioButton("⚡ Unsynchronized (Unsafe)", true);
        unsynchronizedRadio.setFont(UITheme.FONT_BODY_BOLD);
        unsynchronizedRadio.setForeground(new Color(0xFF, 0x70, 0x70));
        unsynchronizedRadio.setOpaque(false);
        unsynchronizedRadio.setFocusPainted(false);

        synchronizedRadio = new JRadioButton(" Synchronized (Safe)", false);
        synchronizedRadio.setFont(UITheme.FONT_BODY_BOLD);
        synchronizedRadio.setForeground(UITheme.COLOR_SEAT_AVAILABLE);
        synchronizedRadio.setOpaque(false);
        synchronizedRadio.setFocusPainted(false);

        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(unsynchronizedRadio);
        modeGroup.add(synchronizedRadio);

        // Action Buttons
        runButton = UITheme.createAccentButton("Run Simulation");
        runButton.setPreferredSize(new Dimension(140, 36));
        runButton.addActionListener(e -> executeSimulation());

        resetButton = UITheme.createSecondaryButton("Reset");
        resetButton.setPreferredSize(new Dimension(80, 36));
        resetButton.addActionListener(e -> resetDashboard());

        controlsCard.add(threadLabel);
        controlsCard.add(threadSpinner);
        controlsCard.add(seatLabel);
        controlsCard.add(seatCombo);
        controlsCard.add(modeLabel);
        controlsCard.add(unsynchronizedRadio);
        controlsCard.add(synchronizedRadio);
        controlsCard.add(runButton);
        controlsCard.add(resetButton);

        // 3. Center Split: Left Metrics & Chart, Right Thread Execution Log
        JPanel centerSplit = new JPanel(new GridLayout(1, 2, 16, 0));
        centerSplit.setOpaque(false);

        // Left Container: Telemetry Metrics Table + Bar Chart + Educational Analysis
        JPanel leftMetricsPanel = new JPanel();
        leftMetricsPanel.setLayout(new BoxLayout(leftMetricsPanel, BoxLayout.Y_AXIS));
        leftMetricsPanel.setOpaque(false);

        // Metrics Table Card (PRD §9.3)
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new GridLayout(5, 2, 10, 8));
        tableCard.setBorder(new EmptyBorder(14, 18, 14, 18));
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        totalReqLabel = addMetricRow(tableCard, "Total Concurrent Requests:", "—");
        successLabel = addMetricRow(tableCard, "Successful Claims:", "—");
        failedLabel = addMetricRow(tableCard, "Failed Claims:", "—");
        duplicateLabel = addMetricRow(tableCard, "Duplicate Claims:", "—");
        durationLabel = addMetricRow(tableCard, "Execution Duration:", "—");

        // Bar Chart
        chartPanel = new ConcurrencyChartPanel();
        chartPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        // Educational Explanation Box
        JPanel explainCard = UITheme.createCardPanel();
        explainCard.setLayout(new BorderLayout());
        explainCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        explainCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        outcomeExplanationLabel = new JLabel("<html><p style='color:#A5A7B0;'>Select simulation mode and click <b>Run Simulation</b> to observe live thread contention.</p></html>");
        outcomeExplanationLabel.setFont(UITheme.FONT_BODY);
        explainCard.add(outcomeExplanationLabel, BorderLayout.CENTER);

        leftMetricsPanel.add(tableCard);
        leftMetricsPanel.add(Box.createVerticalStrut(12));
        leftMetricsPanel.add(chartPanel);
        leftMetricsPanel.add(Box.createVerticalStrut(12));
        leftMetricsPanel.add(explainCard);

        // Right Container: Thread Execution Console Log
        JPanel rightLogPanel = UITheme.createCardPanel();
        rightLogPanel.setLayout(new BorderLayout(0, 8));
        rightLogPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel logTitle = new JLabel("Thread Execution Log (Live Streaming)");
        logTitle.setFont(UITheme.FONT_HEADER_SMALL);
        logTitle.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(0x0C, 0x0E, 0x14));
        logArea.setForeground(new Color(0x38, 0xB5, 0x6A));
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setCaretColor(Color.WHITE);
        logArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane logScroll = new JScrollPane(logArea);
        UITheme.styleScrollPane(logScroll);

        rightLogPanel.add(logTitle, BorderLayout.NORTH);
        rightLogPanel.add(logScroll, BorderLayout.CENTER);

        centerSplit.add(leftMetricsPanel);
        centerSplit.add(rightLogPanel);

        // Top Wrapper
        JPanel topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));
        topWrapper.setOpaque(false);
        topWrapper.add(headerPanel);
        topWrapper.add(Box.createVerticalStrut(12));
        topWrapper.add(controlsCard);

        add(topWrapper, BorderLayout.NORTH);
        add(centerSplit, BorderLayout.CENTER);

        // Connect real-time log streaming from simulator to UI
        simulator.getLogger().setLiveLogListener(entry -> {
            SwingUtilities.invokeLater(() -> {
                logArea.append(entry + "\n");
                logArea.setCaretPosition(logArea.getDocument().getLength());
            });
        });
    }

    private JLabel addMetricRow(JPanel card, String title, String initialVal) {
        JLabel t = new JLabel(title);
        t.setFont(UITheme.FONT_BODY_BOLD);
        t.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        JLabel v = new JLabel(initialVal);
        v.setFont(UITheme.FONT_BODY_BOLD);
        v.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        card.add(t);
        card.add(v);
        return v;
    }

    private void executeSimulation() {
        int threads = (int) threadSpinner.getValue();
        String selectedSeat = ((String) seatCombo.getSelectedItem()).split(" ")[0];
        boolean isSynchronized = synchronizedRadio.isSelected();

        runButton.setEnabled(false);
        runButton.setText("Simulating...");
        logArea.setText("");

        SwingWorker<SimulationResult, Void> worker = new SwingWorker<>() {
            @Override
            protected SimulationResult doInBackground() throws Exception {
                return simulator.runContentionExperiment(threads, selectedSeat, isSynchronized);
            }

            @Override
            protected void done() {
                runButton.setEnabled(true);
                runButton.setText("Run Simulation");
                try {
                    SimulationResult res = get();
                    displayResults(res);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(ConcurrencyLabFrame.this,
                            "Simulation failed: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void displayResults(SimulationResult res) {
        totalReqLabel.setText(String.valueOf(res.getTotalRequests()));
        successLabel.setText(String.valueOf(res.getSuccessfulClaims()));
        failedLabel.setText(String.valueOf(res.getFailedClaims()));
        durationLabel.setText(res.getExecutionDurationMs() + " ms");

        if (res.hasRaceCondition()) {
            duplicateLabel.setText(res.getDuplicateClaims() + " (RACE CONDITION!)");
            duplicateLabel.setForeground(UITheme.COLOR_SEAT_BOOKED);

            outcomeExplanationLabel.setText(
                    "<html><p style='color:#E05252;'><b>⚠ RACE CONDITION DETECTED!</b></p>" +
                    "<p style='color:#FFFFFF; font-size:11px;'>" + res.getSuccessfulClaims() + " threads simultaneously observed seat " +
                    res.getTargetSeatCode() + " as available and claimed it due to lack of synchronization. " +
                    res.getDuplicateClaims() + " duplicate claim(s) would corrupt inventory!</p></html>"
            );
        } else {
            duplicateLabel.setText("0 (Zero Duplicates)");
            duplicateLabel.setForeground(UITheme.COLOR_SEAT_AVAILABLE);

            outcomeExplanationLabel.setText(
                    "<html><p style='color:#38B56A;'><b>✓ SYNCHRONIZATION INTEGRITY VERIFIED</b></p>" +
                    "<p style='color:#FFFFFF; font-size:11px;'>Locking enforced mutual exclusion. Exactly 1 thread (User #" +
                    (res.getWinningUserIds().isEmpty() ? "?" : res.getWinningUserIds().get(0)) + ") succeeded. " +
                    res.getFailedClaims() + " concurrent requests safely rejected.</p></html>"
            );
        }

        chartPanel.updateResult(res);
    }

    private void resetDashboard() {
        totalReqLabel.setText("—");
        successLabel.setText("—");
        failedLabel.setText("—");
        duplicateLabel.setText("—");
        duplicateLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        durationLabel.setText("—");
        outcomeExplanationLabel.setText("<html><p style='color:#A5A7B0;'>Dashboard reset. Choose parameters and click <b>Run Simulation</b>.</p></html>");
        chartPanel.updateResult(null);
        logArea.setText("");
    }
}

