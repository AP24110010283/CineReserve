package database;

import model.Seat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatDAO {

    public List<Seat> getSeatsForScreen(int screenId) throws SQLException {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT seat_id, screen_id, row_label, seat_number, seat_category, price, x_coordinate, y_coordinate " +
                     "FROM seats WHERE screen_id = ? ORDER BY row_label ASC, seat_number ASC;";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, screenId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    seats.add(mapResultSetToSeat(rs));
                }
            }
        }
        return seats;
    }

    /**
     * Loads the complete seat inventory for a given show, marking booked seats as unavailable.
     * Seat availability is show-specific.
     */
    public List<Seat> getSeatInventoryForShow(int showId) throws SQLException {
        List<Seat> seats = new ArrayList<>();

        // 1. Retrieve the screen_id for the show
        int screenId = -1;
        String screenSql = "SELECT screen_id FROM shows WHERE show_id = ?;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(screenSql)) {
            pstmt.setInt(1, showId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    screenId = rs.getInt("screen_id");
                }
            }
        }

        if (screenId == -1) {
            throw new SQLException("Show with ID " + showId + " does not exist.");
        }

        // 2. Fetch all booked seat IDs for this active show
        Set<Integer> bookedSeatIds = new HashSet<>();
        String bookedSql = "SELECT seat_id FROM booking_seats WHERE show_id = ? AND status = 'CONFIRMED';";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(bookedSql)) {
            pstmt.setInt(1, showId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookedSeatIds.add(rs.getInt("seat_id"));
                }
            }
        }

        // 3. Fetch all seats for the screen and assign availability
        List<Seat> screenSeats = getSeatsForScreen(screenId);
        for (Seat seat : screenSeats) {
            if (bookedSeatIds.contains(seat.getSeatId())) {
                seat.setAvailable(false);
            } else {
                seat.setAvailable(true);
            }
            seats.add(seat);
        }

        return seats;
    }

    public Seat getSeatById(int seatId) throws SQLException {
        String sql = "SELECT seat_id, screen_id, row_label, seat_number, seat_category, price, x_coordinate, y_coordinate " +
                     "FROM seats WHERE seat_id = ?;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, seatId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSeat(rs);
                }
            }
        }
        return null;
    }

    private Seat mapResultSetToSeat(ResultSet rs) throws SQLException {
        return new Seat(
                rs.getInt("seat_id"),
                rs.getInt("screen_id"),
                rs.getString("row_label"),
                rs.getInt("seat_number"),
                rs.getString("seat_category"),
                rs.getDouble("price"),
                rs.getDouble("x_coordinate"),
                rs.getDouble("y_coordinate")
        );
    }
}

