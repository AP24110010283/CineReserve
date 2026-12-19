package service;

import database.SeatDAO;
import model.Seat;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service managing seat inventory queries, show-specific availability,
 * and price calculations for selected seat batches.
 */
public class SeatService {

    private final SeatDAO seatDAO;

    public SeatService() {
        this.seatDAO = new SeatDAO();
    }

    public List<Seat> getSeatsForScreen(int screenId) throws SQLException {
        return seatDAO.getSeatsForScreen(screenId);
    }

    public List<Seat> getSeatInventoryForShow(int showId) throws SQLException {
        return seatDAO.getSeatInventoryForShow(showId);
    }

    public double calculateTotalAmount(List<Seat> selectedSeats) {
        if (selectedSeats == null) return 0.0;
        double total = 0.0;
        for (Seat s : selectedSeats) {
            total += s.getPrice();
        }
        return total;
    }

    public boolean areAllSeatsAvailable(List<Seat> seats) {
        if (seats == null || seats.isEmpty()) return false;
        for (Seat s : seats) {
            if (!s.isAvailable()) return false;
        }
        return true;
    }
}

