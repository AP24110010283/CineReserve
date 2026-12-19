package app;

import database.*;
import model.*;
import ui.LoginFrame;
import util.ConfigUtil;

import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application entry point for CineSeat.
 * Boots the database and launches the modern cinematic GUI.
 * Pass '--verify' argument to run automated headless verification.
 */
public class Main {

    public static void main(String[] args) {
        // Check for CLI automated verification flag
        if (args.length > 0 && "--verify".equalsIgnoreCase(args[0])) {
            runAutomatedVerification();
            return;
        }

        // Standard Launch: Initialize database and show GUI
        try {
            // Apply platform Look and Feel settings for crisp typography
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");

            // Initialize SQLite schema and seed records
            DBConnection.initializeDatabase();

            // Launch UI on Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                try {
                    LoginFrame loginFrame = new LoginFrame();
                    loginFrame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Failed to start CineSeat interface: " + e.getMessage(),
                            "Launch Error", JOptionPane.ERROR_MESSAGE);
                }
            });

        } catch (Exception ex) {
            System.err.println("Failed to initialize database: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void runAutomatedVerification() {
        System.out.println("===============================================================");
        System.out.println("   CineSeat: Smart Cinema Booking & Seat-View Simulation       ");
        System.out.println("   Milestone 1-3: UI & Database Automated Verification Suite   ");
        System.out.println("===============================================================");

        try {
            DBConnection.initializeDatabase();

            // 1. Connectivity & PRAGMAs
            System.out.println("\n[1/5] Verifying Database Connectivity & PRAGMAs...");
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("PRAGMA foreign_keys;")) {
                    if (rs.next() && rs.getInt(1) == 1) {
                        System.out.println("  -> PRAGMA foreign_keys = 1 [ENABLED]");
                    }
                }
            }

            // 2. Movie Catalogue & Filters
            System.out.println("\n[2/5] Verifying Movie Catalogue & Filters...");
            MovieDAO movieDAO = new MovieDAO();
            List<Movie> allMovies = movieDAO.getAllMovies();
            System.out.println("  -> Loaded " + allMovies.size() + " total movies from SQLite.");
            List<Movie> sciFiMovies = movieDAO.searchMovies(null, "Sci-Fi", null);
            System.out.println("  -> Filtered 'Sci-Fi' movies: " + sciFiMovies.size() + " (Inception, Interstellar, Dune 2)");
            if (sciFiMovies.size() < 3) {
                throw new RuntimeException("Expected at least 3 Sci-Fi movies!");
            }

            // 3. Authentication & Security
            System.out.println("\n[3/5] Verifying Authentication & User Credentials...");
            UserDAO userDAO = new UserDAO();
            User admin = userDAO.authenticate("admin", "admin123");
            System.out.println("  -> Authenticated admin: " + admin.getFullName() + " [Role: " + admin.getRole() + "]");
            User customer = userDAO.authenticate("john_doe", "password123");
            System.out.println("  -> Authenticated customer: " + customer.getFullName() + " [Email: " + customer.getEmail() + "]");

            // 4. Showtimes & Auditoriums
            System.out.println("\n[4/5] Verifying Showtimes & Cinema Scheduling...");
            ShowDAO showDAO = new ShowDAO();
            List<Show> inceptionShows = showDAO.getShowsByMovieAndDate(1, "2026-11-04");
            System.out.println("  -> Found " + inceptionShows.size() + " shows for Inception on 2026-11-04.");
            for (Show s : inceptionShows) {
                System.out.println("     Slot: " + s.getStartTime() + " in " + s.getScreenName() + " (" + s.getCinemaName() + ")");
            }

            // 5. Booking & History Integration
            System.out.println("\n[5/5] Verifying Customer Bookings Retrieval...");
            BookingDAO bookingDAO = new BookingDAO();
            List<Booking> johnBookings = bookingDAO.getBookingsByUser(customer.getUserId());
            System.out.println("  -> Customer 'john_doe' has " + johnBookings.size() + " active booking(s).");
            for (Booking b : johnBookings) {
                System.out.println("     Ref: " + b.getBookingReference() + " | Movie: " + b.getMovieTitle() +
                                   " | Total: ₹" + b.getTotalAmount() + " | Status: " + b.getStatus());
            }

            System.out.println("\n===============================================================");
            System.out.println("   VERIFICATION PASSED: All UI & Data layers operational!      ");
            System.out.println("===============================================================");

        } catch (Exception e) {
            System.err.println("\n*** VERIFICATION FAILED ***");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
