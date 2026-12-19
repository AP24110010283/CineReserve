package database;

import model.Booking;
import model.BookingSeat;
import model.Seat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Handles database operations for customer reservations and individual seat bookings.
 * Enforces atomic transactions, concurrency validation, and database-level rollback.
 */
public class BookingDAO {

    /**
     * Atomically books multiple seats for a user and show within a single transaction.
     * If any seat is already booked or a constraint fails, the entire transaction is rolled back.
     */
    public Booking createBooking(int userId, int showId, List<Seat> seatsToBook) throws SQLException {
        if (seatsToBook == null || seatsToBook.isEmpty()) {
            throw new IllegalArgumentException("Cannot create booking with empty seat selection.");
        }

        seatsToBook = List.copyOf(seatsToBook);

        String bookingRef = "CS-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        String insertBookingSql = "INSERT INTO bookings (booking_reference, user_id, show_id, total_amount, booking_time, status) " +
                                  "VALUES (?, ?, ?, ?, datetime('now'), 'CONFIRMED');";
        String checkSeatSql = "SELECT seat_id FROM booking_seats WHERE show_id = ? AND seat_id = ? AND status = 'CONFIRMED';";
        String insertSeatSql = "INSERT INTO booking_seats (booking_id, show_id, seat_id, seat_price, status) " +
                               "VALUES (?, ?, ?, ?, 'CONFIRMED');";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Begin transaction

            try {
                double totalAmount = 0;
                java.util.Map<Integer, Double> prices = new java.util.HashMap<>();
                String validateSql = "SELECT se.price FROM seats se JOIN shows sh ON sh.screen_id=se.screen_id " +
                        "WHERE sh.show_id=? AND sh.status='ACTIVE' AND se.seat_id=?";
                for (Seat seat : seatsToBook) {
                    if (prices.containsKey(seat.getSeatId())) throw new IllegalArgumentException("A seat was selected twice.");
                    try (PreparedStatement validation = conn.prepareStatement(validateSql)) {
                        validation.setInt(1, showId);
                        validation.setInt(2, seat.getSeatId());
                        try (ResultSet rs = validation.executeQuery()) {
                            if (!rs.next()) throw new SQLException("This seat is not available on the selected screen or the show is no longer active.");
                            double price = rs.getDouble(1);
                            prices.put(seat.getSeatId(), price);
                            totalAmount += price;
                        }
                    }
                }
                // 1. Verify that NONE of the seats are already booked
                for (Seat seat : seatsToBook) {
                    try (PreparedStatement checkStmt = conn.prepareStatement(checkSeatSql)) {
                        checkStmt.setInt(1, showId);
                        checkStmt.setInt(2, seat.getSeatId());
                        try (ResultSet rs = checkStmt.executeQuery()) {
                            if (rs.next()) {
                                throw new SQLException("Seat " + seat.getSeatCode() + " is already booked for this show.");
                            }
                        }
                    }
                }

                // 2. Insert Booking record
                int bookingId;
                try (PreparedStatement bookingStmt = conn.prepareStatement(insertBookingSql, Statement.RETURN_GENERATED_KEYS)) {
                    bookingStmt.setString(1, bookingRef);
                    bookingStmt.setInt(2, userId);
                    bookingStmt.setInt(3, showId);
                    bookingStmt.setDouble(4, totalAmount);
                    bookingStmt.executeUpdate();

                    try (ResultSet keys = bookingStmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            bookingId = keys.getInt(1);
                        } else {
                            throw new SQLException("Failed to obtain generated ID for booking.");
                        }
                    }
                }

                // 3. Insert individual seat lines into booking_seats
                for (Seat seat : seatsToBook) {
                    try (PreparedStatement seatStmt = conn.prepareStatement(insertSeatSql)) {
                        seatStmt.setInt(1, bookingId);
                        seatStmt.setInt(2, showId);
                        seatStmt.setInt(3, seat.getSeatId());
                        seatStmt.setDouble(4, prices.get(seat.getSeatId()));
                        seatStmt.executeUpdate();
                    }
                }

                conn.commit(); // Commit transaction atomically

                return getBookingById(bookingId);

            } catch (SQLException | RuntimeException ex) {
                conn.rollback(); // Rollback entire transaction
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Retrieves all bookings made by a user along with movie and cinema details.
     */
    public List<Booking> getBookingsByUser(int userId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.booking_id, b.booking_reference, b.user_id, b.show_id, b.total_amount, b.booking_time, b.status, " +
                     "u.full_name as customer_name, m.title as movie_title, s.show_date, s.start_time, " +
                     "sc.screen_name, c.cinema_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN shows s ON b.show_id = s.show_id " +
                     "JOIN movies m ON s.movie_id = m.movie_id " +
                     "JOIN screens sc ON s.screen_id = sc.screen_id " +
                     "JOIN cinemas c ON sc.cinema_id = c.cinema_id " +
                     "WHERE b.user_id = ? " +
                     "ORDER BY b.booking_time DESC;";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Booking b = mapResultSetToBooking(rs);
                    b.setBookedSeats(getSeatsForBooking(b.getBookingId()));
                    bookings.add(b);
                }
            }
        }
        return bookings;
    }

    /**
     * Retrieves a specific booking by its ID.
     */
    public Booking getBookingById(int bookingId) throws SQLException {
        String sql = "SELECT b.booking_id, b.booking_reference, b.user_id, b.show_id, b.total_amount, b.booking_time, b.status, " +
                     "u.full_name as customer_name, m.title as movie_title, s.show_date, s.start_time, " +
                     "sc.screen_name, c.cinema_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN shows s ON b.show_id = s.show_id " +
                     "JOIN movies m ON s.movie_id = m.movie_id " +
                     "JOIN screens sc ON s.screen_id = sc.screen_id " +
                     "JOIN cinemas c ON sc.cinema_id = c.cinema_id " +
                     "WHERE b.booking_id = ?;";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Booking b = mapResultSetToBooking(rs);
                    b.setBookedSeats(getSeatsForBooking(bookingId));
                    return b;
                }
            }
        }
        return null;
    }

    /**
     * Cancels an existing booking within a transaction.
     * Updates status in bookings and booking_seats to 'CANCELLED', freeing the seats.
     */
    public boolean cancelBooking(int bookingId, int userId) throws SQLException {
        String updateBookingSql = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ? AND user_id = ? AND status = 'CONFIRMED';";
        String updateSeatsSql = "UPDATE booking_seats SET status = 'CANCELLED' WHERE booking_id = ?;";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int affected;
                try (PreparedStatement bStmt = conn.prepareStatement(updateBookingSql)) {
                    bStmt.setInt(1, bookingId);
                    bStmt.setInt(2, userId);
                    affected = bStmt.executeUpdate();
                }

                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement sStmt = conn.prepareStatement(updateSeatsSql)) {
                    sStmt.setInt(1, bookingId);
                    sStmt.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<BookingSeat> getSeatsForBooking(int bookingId) throws SQLException {
        List<BookingSeat> seats = new ArrayList<>();
        String sql = "SELECT bs.booking_seat_id, bs.booking_id, bs.show_id, bs.seat_id, bs.seat_price, bs.status, " +
                     "s.row_label, s.seat_number, s.seat_category " +
                     "FROM booking_seats bs " +
                     "JOIN seats s ON bs.seat_id = s.seat_id " +
                     "WHERE bs.booking_id = ?;";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    BookingSeat bs = new BookingSeat(
                            rs.getInt("booking_seat_id"),
                            rs.getInt("booking_id"),
                            rs.getInt("show_id"),
                            rs.getInt("seat_id"),
                            rs.getDouble("seat_price"),
                            rs.getString("status")
                    );
                    bs.setRowLabel(rs.getString("row_label"));
                    bs.setSeatNumber(rs.getInt("seat_number"));
                    bs.setSeatCategory(rs.getString("seat_category"));
                    seats.add(bs);
                }
            }
        }
        return seats;
    }

    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking(
                rs.getInt("booking_id"),
                rs.getString("booking_reference"),
                rs.getInt("user_id"),
                rs.getInt("show_id"),
                rs.getDouble("total_amount"),
                rs.getString("booking_time"),
                rs.getString("status")
        );
        b.setCustomerName(rs.getString("customer_name"));
        b.setMovieTitle(rs.getString("movie_title"));
        b.setShowDate(rs.getString("show_date"));
        b.setStartTime(rs.getString("start_time"));
        b.setScreenName(rs.getString("screen_name"));
        b.setCinemaName(rs.getString("cinema_name"));
        return b;
    }
}

