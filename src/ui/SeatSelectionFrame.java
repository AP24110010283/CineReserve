package ui;

import database.BookingDAO;
import database.MovieDAO;
import database.SeatDAO;
import model.Booking;
import model.Movie;
import model.Seat;
import model.Show;
import model.User;
import ui.components.Auditorium3DView;
import ui.components.SeatMapPanel;
import ui.components.SeatPreviewPanel;
import util.PriceUtil;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Milestone 4 & 5 Upgrade: Next-Gen 3D Cinema Seat Selection & Booking Screen.
 * Combines full interactive JavaFX 3D auditorium with direct picking and seat-view simulation,
 * side-by-side 2D seating layout, and atomic multithreaded booking persistence.
 */
public class SeatSelectionFrame extends JPanel {

    private final Show show;
    private final User currentUser;
    private final Runnable onBack;
    private final Consumer<Booking> onBookingConfirmed;

    private final SeatDAO seatDAO;
    private final service.BookingService bookingService;
    private boolean bookingInProgress;
    private boolean inventoryLoading;
    private final MovieDAO movieDAO;

    // View Components
    private final Auditorium3DView auditorium3DView;
    private final SeatMapPanel seatMapPanel;
    private final SeatPreviewPanel seatPreviewPanel;

    // Card Layout Container for View Switching
    private final CardLayout cardLayout;
    private final JPanel viewCardContainer;
    private final JButton btnMode3D;
    private final JButton btnMode2D;

    // Selected Seats State
    private final List<Seat> currentSelectedSeats = new ArrayList<>();

    // Bottom summary components
    private final JLabel selectedSeatsLabel;
    private final JLabel totalAmountLabel;
    private final JButton confirmButton;
    private final JButton clearButton;

    public SeatSelectionFrame(Show show, User currentUser, Runnable onBack, Consumer<Booking> onBookingConfirmed) {
        this.show = show;
        this.currentUser = currentUser;
        this.onBack = onBack;
        this.onBookingConfirmed = onBookingConfirmed;

        this.seatDAO = new SeatDAO();
        this.bookingService = new service.BookingService();
        this.movieDAO = new MovieDAO();

        setLayout(new BorderLayout(0, 10));
        setBackground(UITheme.COLOR_BG_MAIN);
        setBorder(new EmptyBorder(12, 20, 12, 20));

        // 1. Initialize 3D and 2D components
        auditorium3DView = new Auditorium3DView();
        seatMapPanel = new SeatMapPanel();
        seatPreviewPanel = new SeatPreviewPanel(show.getMovieTitle());

        // Connect 3D interactions
        auditorium3DView.setOnSelectionChanged(this::handleSelectionChangedFrom3D);
        auditorium3DView.setOnSeatHoverOrFocus(this::handleSeatHoverOrFocus);

        // Connect 2D interactions
        seatMapPanel.setOnSelectionChanged(this::handleSelectionChangedFrom2D);
        seatMapPanel.setOnSeatHoverOrFocus(this::handleSeatHoverOrFocus);

        // 2. Center Card Workspace
        cardLayout = new CardLayout();
        viewCardContainer = new JPanel(cardLayout);
        viewCardContainer.setOpaque(false);

        // Card 1: 3D Interactive Cinema Auditorium (Primary Default)
        JPanel card3D = new JPanel(new BorderLayout());
        card3D.setOpaque(false);
        card3D.add(auditorium3DView, BorderLayout.CENTER);

        // Card 2: 2D Seating Layout + Java2D Perspective Simulator
        JPanel card2D = new JPanel(new BorderLayout(14, 0));
        card2D.setOpaque(false);
        card2D.add(seatMapPanel, BorderLayout.CENTER);
        card2D.add(seatPreviewPanel, BorderLayout.EAST);

        viewCardContainer.add(card3D, "MODE_3D");
        viewCardContainer.add(card2D, "MODE_2D");

        // 3. Top Bar: Navigation, Show Info, and View Switcher
        btnMode3D = UITheme.createAccentButton("3D auditorium");
        btnMode2D = UITheme.createSecondaryButton("Seat map");

        btnMode3D.addActionListener(e -> switchViewMode(true));
        btnMode2D.addActionListener(e -> switchViewMode(false));

        JPanel topBar = createTopBar();
        add(topBar, BorderLayout.NORTH);
        add(viewCardContainer, BorderLayout.CENTER);

        // 4. Bottom Summary Bar
        JPanel summaryBar = UITheme.createCardPanel();
        summaryBar.setLayout(new BorderLayout(16, 0));
        summaryBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JPanel summaryLeft = new JPanel(new GridLayout(2, 1, 0, 2));
        summaryLeft.setOpaque(false);

        selectedSeatsLabel = new JLabel("Selected Seats: None");
        selectedSeatsLabel.setFont(UITheme.FONT_BODY_BOLD);
        selectedSeatsLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        totalAmountLabel = new JLabel("Total: ₹0.00 (0 Tickets)");
        totalAmountLabel.setFont(UITheme.FONT_BODY);
        totalAmountLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        summaryLeft.add(selectedSeatsLabel);
        summaryLeft.add(totalAmountLabel);

        JPanel actionsRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionsRight.setOpaque(false);

        clearButton = UITheme.createSecondaryButton("Clear Selection");
        clearButton.setEnabled(false);
        clearButton.addActionListener(e -> clearAllSelections());

        confirmButton = UITheme.createAccentButton("Review booking →");
        confirmButton.setEnabled(false);
        confirmButton.addActionListener(e -> performBooking());

        actionsRight.add(clearButton);
        actionsRight.add(confirmButton);

        summaryBar.add(summaryLeft, BorderLayout.CENTER);
        summaryBar.add(actionsRight, BorderLayout.EAST);

        add(summaryBar, BorderLayout.SOUTH);

        // 5. Load Show Inventory & Movie Artwork from SQLite
        loadShowSeatInventory();
    }

    public boolean isBookingInProgress() { return bookingInProgress; }

    private void switchViewMode(boolean is3D) {
        if (bookingInProgress) return;
        if (is3D) {
            cardLayout.show(viewCardContainer, "MODE_3D");
            btnMode3D.setBackground(UITheme.COLOR_ACCENT);
            btnMode3D.setForeground(UITheme.COLOR_BG_MAIN);
            btnMode2D.setBackground(UITheme.COLOR_CARD);
            btnMode2D.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        } else {
            cardLayout.show(viewCardContainer, "MODE_2D");
            btnMode2D.setBackground(UITheme.COLOR_ACCENT);
            btnMode2D.setForeground(UITheme.COLOR_BG_MAIN);
            btnMode3D.setBackground(UITheme.COLOR_CARD);
            btnMode3D.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        }
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout(14, 0));
        bar.setOpaque(false);

        JButton backBtn = UITheme.createSecondaryButton("← Back");
        backBtn.addActionListener(e -> {
            if (!bookingInProgress && onBack != null) onBack.run();
        });

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
        info.setOpaque(false);

        JLabel movieTitleLabel = new JLabel(show.getMovieTitle());
        movieTitleLabel.setFont(UITheme.FONT_HEADER_MED);
        movieTitleLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        JLabel showDetailsLabel = new JLabel(show.getShowDate() + " at " + show.getStartTime() +
                " • " + show.getCinemaName() + " (" + show.getScreenName() + ")");
        showDetailsLabel.setFont(UITheme.FONT_BODY);
        showDetailsLabel.setForeground(UITheme.COLOR_ACCENT);

        info.add(movieTitleLabel);
        info.add(showDetailsLabel);

        // Switcher Bar on Top Right
        JPanel switcherPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        switcherPanel.setOpaque(false);
        switcherPanel.add(btnMode3D);
        switcherPanel.add(btnMode2D);

        bar.add(backBtn, BorderLayout.WEST);
        bar.add(info, BorderLayout.CENTER);
        bar.add(switcherPanel, BorderLayout.EAST);
        return bar;
    }

    private void loadShowSeatInventory() {
        inventoryLoading = true;
        currentSelectedSeats.clear();
        updateSummaryUI();
        SwingWorker<List<Seat>, Void> worker = new SwingWorker<>() {
            private Movie movieObj;

            @Override
            protected List<Seat> doInBackground() throws Exception {
                try {
                    movieObj = movieDAO.getMovieById(show.getMovieId());
                } catch (Exception ignored) {}
                return seatDAO.getSeatInventoryForShow(show.getShowId());
            }

            @Override
            protected void done() {
                try {
                    List<Seat> seats = get();
                    inventoryLoading = false;
                    currentSelectedSeats.clear();
                    updateSummaryUI();
                    if (movieObj != null) {
                        auditorium3DView.setMovie(movieObj);
                    }
                    auditorium3DView.populateSeats(seats);
                    seatMapPanel.populateSeats(seats);

                    // Set default 2D preview to optimal central seat (G7)
                    for (Seat s : seats) {
                        if ("G".equals(s.getRowLabel()) && s.getSeatNumber() == 7) {
                            seatPreviewPanel.updatePreview(s, null);
                            break;
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SeatSelectionFrame.this,
                            "Failed to load auditorium seating: " + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void handleSelectionChangedFrom3D(List<Seat> selected) {
        if (bookingInProgress || inventoryLoading) return;
        currentSelectedSeats.clear();
        if (selected != null) currentSelectedSeats.addAll(selected);

        // Sync to 2D
        seatMapPanel.setExternalSelection(currentSelectedSeats);
        updateSummaryUI();
    }

    private void handleSelectionChangedFrom2D(List<Seat> selected) {
        if (bookingInProgress || inventoryLoading) return;
        currentSelectedSeats.clear();
        if (selected != null) currentSelectedSeats.addAll(selected);

        // Sync to 3D
        auditorium3DView.setExternalSelection(currentSelectedSeats);
        updateSummaryUI();
        // Keep the chosen map mode while selecting several seats.
    }

    private void updateSummaryUI() {
        if (currentSelectedSeats.isEmpty()) {
            selectedSeatsLabel.setText("Selected Seats: None");
            totalAmountLabel.setText("Total: ₹0.00 (0 Tickets)");
            confirmButton.setEnabled(false);
            clearButton.setEnabled(false);
        } else {
            StringBuilder sb = new StringBuilder("Selected Seats: ");
            double total = 0.0;
            for (int i = 0; i < currentSelectedSeats.size(); i++) {
                Seat s = currentSelectedSeats.get(i);
                sb.append(s.getSeatCode());
                if (i < currentSelectedSeats.size() - 1) sb.append(", ");
                total += s.getPrice();
            }
            selectedSeatsLabel.setText(sb.toString());
            totalAmountLabel.setText("Total: " + PriceUtil.formatPrice(total) + " (" + currentSelectedSeats.size() + " Ticket" + (currentSelectedSeats.size() == 1 ? "" : "s") + ")");
            confirmButton.setEnabled(!bookingInProgress && !inventoryLoading && !currentSelectedSeats.isEmpty());
            clearButton.setEnabled(!bookingInProgress && !inventoryLoading);

            // Update 2D simulator to last selected seat
            seatPreviewPanel.updatePreview(currentSelectedSeats.get(currentSelectedSeats.size() - 1), null);
        }
    }

    private void handleSeatHoverOrFocus(Seat seat) {
        if (seat != null) {
            seatPreviewPanel.updatePreview(seat, null);
        }
    }

    private void clearAllSelections() {
        currentSelectedSeats.clear();
        auditorium3DView.clearSelection();
        seatMapPanel.clearSelection();
        updateSummaryUI();
    }

    private void performBooking() {
        if (bookingInProgress || inventoryLoading || currentSelectedSeats.isEmpty()) return;

        double totalAmount = 0.0;
        StringBuilder seatsSummary = new StringBuilder();
        for (Seat s : currentSelectedSeats) {
            totalAmount += s.getPrice();
            seatsSummary.append(s.getSeatCode()).append(" (").append(s.getSeatCategory()).append("), ");
        }
        String seatsText = seatsSummary.substring(0, seatsSummary.length() - 2);

        JPanel confirmation = new JPanel(new BorderLayout(0, 16));
        confirmation.setBackground(UITheme.COLOR_BG_SECONDARY);
        confirmation.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel title = new JLabel("Review your reservation");
        title.setFont(UITheme.FONT_HEADER_MED);
        title.setForeground(UITheme.COLOR_ACCENT);
        confirmation.add(title, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(6, 2, 18, 12));
        details.setOpaque(false);
        addBookingDetail(details, "MOVIE", show.getMovieTitle());
        addBookingDetail(details, "SHOWTIME", show.getShowDate() + "  " + show.getStartTime());
        addBookingDetail(details, "CINEMA", show.getCinemaName());
        addBookingDetail(details, "SCREEN", show.getScreenName());
        addBookingDetail(details, "SELECTED SEATS", seatsText);
        addBookingDetail(details, "TOTAL", PriceUtil.formatPrice(totalAmount));
        confirmation.add(details, BorderLayout.CENTER);

        JLabel note = new JLabel("Payment is simulated. Seats are reserved only after confirmation.");
        note.setFont(UITheme.FONT_SMALL);
        note.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        confirmation.add(note, BorderLayout.SOUTH);

        int confirm = JOptionPane.showConfirmDialog(
                this, confirmation, "CineReserve | Booking Review",
                JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        bookingInProgress = true;
        auditorium3DView.setInteractionEnabled(false);
        setSeatMapEnabled(false);
        clearButton.setEnabled(false);
        confirmButton.setEnabled(false);
        confirmButton.setText("Reserving...");

        final List<Seat> seatsToBook = new ArrayList<>(currentSelectedSeats);

        // Execute atomic database reservation
        SwingWorker<Booking, Void> worker = new SwingWorker<>() {
            @Override
            protected Booking doInBackground() throws Exception {
                return bookingService.bookSeats(currentUser.getUserId(), show.getShowId(), seatsToBook);
            }

            @Override
            protected void done() {
                bookingInProgress = false;
                auditorium3DView.setInteractionEnabled(true);
                setSeatMapEnabled(true);
                confirmButton.setEnabled(!bookingInProgress && !inventoryLoading && !currentSelectedSeats.isEmpty());
                confirmButton.setText("Review booking →");
                try {
                    Booking confirmedBooking = get();
                    JPanel success = new JPanel(new BorderLayout(0, 12));
                    success.setBackground(UITheme.COLOR_BG_SECONDARY);
                    success.setBorder(new EmptyBorder(18, 20, 18, 20));
                    JLabel successTitle = new JLabel("BOOKING CONFIRMED");
                    successTitle.setFont(UITheme.FONT_HEADER_MED);
                    successTitle.setForeground(UITheme.COLOR_SEAT_AVAILABLE);
                    success.add(successTitle, BorderLayout.NORTH);
                    JPanel ticketDetails = new JPanel(new GridLayout(4, 2, 18, 12));
                    ticketDetails.setOpaque(false);
                    addBookingDetail(ticketDetails, "REFERENCE", confirmedBooking.getBookingReference());
                    addBookingDetail(ticketDetails, "MOVIE", show.getMovieTitle());
                    addBookingDetail(ticketDetails, "SEATS", seatsText);
                    addBookingDetail(ticketDetails, "TOTAL", PriceUtil.formatPrice(confirmedBooking.getTotalAmount()));
                    success.add(ticketDetails, BorderLayout.CENTER);
                    JLabel savedNote = new JLabel("Your ticket is saved in My Bookings.");
                    savedNote.setFont(UITheme.FONT_SMALL);
                    savedNote.setForeground(UITheme.COLOR_TEXT_SECONDARY);
                    success.add(savedNote, BorderLayout.SOUTH);
                    JOptionPane.showMessageDialog(SeatSelectionFrame.this, success,
                            "CineReserve | Ticket Confirmed", JOptionPane.PLAIN_MESSAGE);

                    if (onBookingConfirmed != null) {
                        onBookingConfirmed.accept(confirmedBooking);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                            SeatSelectionFrame.this,
                            "Reservation failed: " + cause.getMessage() + "\nRefreshing current seat availability...",
                            "Booking Conflict",
                            JOptionPane.ERROR_MESSAGE
                    );
                    loadShowSeatInventory(); // Reload to refresh booked seats
                }
            }
        };
        worker.execute();
    }
    private void setSeatMapEnabled(boolean enabled) {
        setChildrenEnabled(seatMapPanel, enabled);
    }

    private static void setChildrenEnabled(Container container, boolean enabled) {
        for (Component component : container.getComponents()) {
            component.setEnabled(enabled);
            if (component instanceof Container child) setChildrenEnabled(child, enabled);
        }
    }

    private static void addBookingDetail(JPanel panel, String labelText, String valueText) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        label.setFont(UITheme.FONT_SMALL_BOLD);
        JLabel value = new JLabel(valueText);
        value.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        value.setFont(UITheme.FONT_BODY_BOLD);
        panel.add(label);
        panel.add(value);
    }

}
