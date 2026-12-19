package ui;

import database.BookingDAO;
import model.Booking;
import model.BookingSeat;
import model.Movie;
import model.Show;
import model.User;
import service.AuthService;
import util.PriceUtil;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Main application dashboard and navigation container.
 * Features persistent dark sidebar (PRD §11.4) and dynamic view switching.
 */
public class DashboardFrame extends JFrame {

    private final User currentUser;
    private final AuthService authService;
    private final JPanel contentContainer;
    private final CardLayout cardLayout;

    // View Identifiers
    private static final String VIEW_CATALOGUE = "CATALOGUE";
    private static final String VIEW_DETAILS = "DETAILS";
    private static final String VIEW_SHOWTIMES = "SHOWTIMES";
    private static final String VIEW_SEATS = "SEATS";
    private static final String VIEW_BOOKINGS = "BOOKINGS";
    private static final String VIEW_CONCURRENCY = "CONCURRENCY";
    private static final String VIEW_PROFILE = "PROFILE";

    // Dynamic views
    private MovieFrame movieCataloguePanel;
    private MovieDetailsFrame movieDetailsPanel;
    private ShowtimeFrame showtimeSelectionPanel;
    private SeatSelectionFrame seatSelectionPanel;
    private JPanel bookingsPanel;

    public DashboardFrame(User user) {
        this.currentUser = user;
        this.authService = AuthService.getInstance();

        setTitle("CineReserve — Movies, your way");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 860);
        setMinimumSize(new Dimension(1080, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.COLOR_BG_MAIN);

        setLayout(new BorderLayout());

        // 1. Sidebar Navigation (PRD §11.4)
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.NORTH);

        // 2. Central Content Area with CardLayout
        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setBackground(UITheme.COLOR_BG_MAIN);

        // Initialize Catalogue View
        movieCataloguePanel = new MovieFrame(this::showMovieDetails);
        contentContainer.add(movieCataloguePanel, VIEW_CATALOGUE);

        // Initialize Bookings View
        bookingsPanel = createBookingsView();
        contentContainer.add(bookingsPanel, VIEW_BOOKINGS);

        // Initialize Concurrency Lab View (PRD Section 9)
        ConcurrencyLabFrame concurrencyPanel = new ConcurrencyLabFrame();
        contentContainer.add(concurrencyPanel, VIEW_CONCURRENCY);

        // Initialize Profile View
        JPanel profilePanel = createProfileView();
        contentContainer.add(profilePanel, VIEW_PROFILE);

        add(contentContainer, BorderLayout.CENTER);

        // Show default catalogue
        cardLayout.show(contentContainer, VIEW_CATALOGUE);
    }

    private JPanel createSidebar() {
        JPanel nav = new JPanel(new BorderLayout(30, 0));
        nav.setBackground(UITheme.COLOR_BG_SECONDARY);
        nav.setBorder(new EmptyBorder(16, 32, 16, 32));
        JLabel brand = new JLabel("CineReserve  /  CINEMA");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brand.setForeground(UITheme.COLOR_ACCENT);
        nav.add(brand, BorderLayout.WEST);
        JPanel links = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        links.setOpaque(false);
        links.add(createNavButton("Movies", () -> { movieCataloguePanel.retryIfFailed(); cardLayout.show(contentContainer, VIEW_CATALOGUE); }));
        links.add(createNavButton("My Bookings", () -> { reloadBookings(); cardLayout.show(contentContainer, VIEW_BOOKINGS); }));
        links.add(createNavButton("Java Lab", () -> cardLayout.show(contentContainer, VIEW_CONCURRENCY)));
        links.add(createNavButton("My Account", () -> cardLayout.show(contentContainer, VIEW_PROFILE)));
        links.add(createNavButton("Sign out", this::performLogout));
        nav.add(links, BorderLayout.EAST);
        return nav;
    }

    private JButton createNavButton(String label, Runnable action) {
        JButton button = UITheme.createSecondaryButton(label);
        button.addActionListener(e -> {
            if (seatSelectionPanel != null && seatSelectionPanel.isBookingInProgress()) return;
            action.run();
        });
        return button;
    }

    public void showMovieDetails(Movie movie) {
        if (movieDetailsPanel != null) contentContainer.remove(movieDetailsPanel);
        movieDetailsPanel = new MovieDetailsFrame(
                movie,
                () -> cardLayout.show(contentContainer, VIEW_CATALOGUE),
                this::showShowtimes
        );
        contentContainer.add(movieDetailsPanel, VIEW_DETAILS);
        cardLayout.show(contentContainer, VIEW_DETAILS);
    }

    public void showShowtimes(Show show) {
        // Look up full movie details for the show
        Movie movie = null;
        try {
            movie = new database.MovieDAO().getMovieById(show.getMovieId());
        } catch (SQLException ignored) {}

        if (movie == null) {
            movie = new Movie(show.getMovieId(), show.getMovieTitle(), "", "Action", "English", 120, "2026-11-04", null, "NOW_SHOWING");
        }

        if (showtimeSelectionPanel != null) contentContainer.remove(showtimeSelectionPanel);
        showtimeSelectionPanel = new ShowtimeFrame(
                movie,
                () -> cardLayout.show(contentContainer, VIEW_DETAILS),
                this::proceedToSeatSelection
        );
        contentContainer.add(showtimeSelectionPanel, VIEW_SHOWTIMES);
        cardLayout.show(contentContainer, VIEW_SHOWTIMES);
    }

    private void proceedToSeatSelection(Show show) {
        if (seatSelectionPanel != null) contentContainer.remove(seatSelectionPanel);
        seatSelectionPanel = new SeatSelectionFrame(
                show,
                currentUser,
                () -> cardLayout.show(contentContainer, VIEW_SHOWTIMES),
                this::handleBookingSuccess
        );
        contentContainer.add(seatSelectionPanel, VIEW_SEATS);
        cardLayout.show(contentContainer, VIEW_SEATS);
    }

    private void handleBookingSuccess(Booking booking) {
        reloadBookings();
        cardLayout.show(contentContainer, VIEW_BOOKINGS);
    }

    private JPanel createBookingsView() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.COLOR_BG_MAIN);
        panel.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel title = new JLabel("Your tickets");
        title.setFont(UITheme.FONT_HEADER_LARGE);
        title.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        JPanel listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(UITheme.COLOR_BG_MAIN);

        JScrollPane scrollPane = new JScrollPane(listContainer);
        UITheme.styleScrollPane(scrollPane);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void reloadBookings() {
        JScrollPane sp = (JScrollPane) bookingsPanel.getComponent(1);
        JPanel listContainer = (JPanel) sp.getViewport().getView();
        listContainer.removeAll();

        SwingWorker<List<Booking>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Booking> doInBackground() throws Exception {
                return new BookingDAO().getBookingsByUser(currentUser.getUserId());
            }

            @Override
            protected void done() {
                try {
                    List<Booking> list = get();
                    if (list.isEmpty()) {
                        JLabel empty = new JLabel("No booking records found for this account.");
                        empty.setFont(UITheme.FONT_BODY_LARGE);
                        empty.setForeground(UITheme.COLOR_TEXT_MUTED);
                        empty.setBorder(new EmptyBorder(20, 0, 0, 0));
                        listContainer.add(empty);
                    } else {
                        for (Booking b : list) {
                            JPanel card = UITheme.createCardPanel();
                            card.setLayout(new BorderLayout(14, 0));
                            card.setBorder(new EmptyBorder(14, 18, 14, 18));
                            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

                            JPanel left = new JPanel(new GridLayout(3, 1, 0, 3));
                            left.setOpaque(false);
                            JLabel refLabel = new JLabel("Ref: " + b.getBookingReference() + "  (" + b.getStatus() + ")");
                            refLabel.setFont(UITheme.FONT_HEADER_SMALL);
                            refLabel.setForeground(b.isConfirmed() ? UITheme.COLOR_SEAT_AVAILABLE : UITheme.COLOR_SEAT_BOOKED);

                            JLabel movieInfo = new JLabel(b.getMovieTitle() + " • " + b.getShowDate() + " at " + b.getStartTime() + " (" + b.getScreenName() + ")");
                            movieInfo.setFont(UITheme.FONT_BODY);
                            movieInfo.setForeground(UITheme.COLOR_TEXT_PRIMARY);

                            StringBuilder seatsStr = new StringBuilder("Seats: ");
                            for (BookingSeat bs : b.getBookedSeats()) {
                                seatsStr.append(bs.getSeatCode()).append(" ");
                            }
                            JLabel seatsLabel = new JLabel(seatsStr.toString());
                            seatsLabel.setFont(UITheme.FONT_SMALL);
                            seatsLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

                            left.add(refLabel);
                            left.add(movieInfo);
                            left.add(seatsLabel);

                            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
                            right.setOpaque(false);
                            JLabel totalLabel = new JLabel(PriceUtil.formatPrice(b.getTotalAmount()));
                            totalLabel.setFont(UITheme.FONT_HEADER_MED);
                            totalLabel.setForeground(UITheme.COLOR_ACCENT);
                            right.add(totalLabel);

                            if (b.isConfirmed()) {
                                JButton cancelBtn = UITheme.createSecondaryButton("Cancel");
                                cancelBtn.setForeground(UITheme.COLOR_SEAT_BOOKED);
                                cancelBtn.addActionListener(e -> {
                                    int confirm = JOptionPane.showConfirmDialog(DashboardFrame.this,
                                            "Are you sure you want to cancel booking " + b.getBookingReference() + "?",
                                            "Cancel Reservation", JOptionPane.YES_NO_OPTION);
                                    if (confirm == JOptionPane.YES_OPTION) {
                                        try {
                                            new BookingDAO().cancelBooking(b.getBookingId(), currentUser.getUserId());
                                            reloadBookings();
                                        } catch (SQLException ex) {
                                            JOptionPane.showMessageDialog(DashboardFrame.this, "Cancellation failed: " + ex.getMessage());
                                        }
                                    }
                                });
                                right.add(cancelBtn);
                            }

                            card.add(left, BorderLayout.CENTER);
                            card.add(right, BorderLayout.EAST);
                            listContainer.add(card);
                            listContainer.add(Box.createVerticalStrut(10));
                        }
                    }
                    listContainer.revalidate();
                    listContainer.repaint();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private JPanel createProfileView() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.COLOR_BG_MAIN);
        panel.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel title = new JLabel("Your account");
        title.setFont(UITheme.FONT_HEADER_LARGE);
        title.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridLayout(5, 2, 10, 16));
        card.setBorder(new EmptyBorder(24, 24, 24, 24));
        card.setMaximumSize(new Dimension(600, 240));

        addProfileRow(card, "Full Name:", currentUser.getFullName());
        addProfileRow(card, "Username:", currentUser.getUsername());
        addProfileRow(card, "Email Address:", currentUser.getEmail());
        addProfileRow(card, "User Role:", currentUser.getRole());
        addProfileRow(card, "Member Since:", currentUser.getCreatedAt() != null ? currentUser.getCreatedAt() : "2026-11-04");

        panel.add(title, BorderLayout.NORTH);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private void addProfileRow(JPanel card, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_BODY_BOLD);
        l.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        JLabel v = new JLabel(value);
        v.setFont(UITheme.FONT_BODY);
        v.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        card.add(l);
        card.add(v);
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to sign out?",
                "Sign Out", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }
}

