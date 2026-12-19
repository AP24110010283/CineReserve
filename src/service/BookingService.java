package service;

import concurrency.BookingSimulator;
import concurrency.SeatLockManager;
import concurrency.SimulationResult;
import database.BookingDAO;
import model.Booking;
import model.Seat;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service managing transactional seat reservations, multi-seat ordering to avoid deadlocks,
 * and dispatching concurrency laboratory simulations.
 */
public class BookingService {

    private final BookingDAO bookingDAO;
    private static final SeatLockManager lockManager = new SeatLockManager();
    private final BookingSimulator simulator;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.simulator = new BookingSimulator();
    }

    /**
     * Confirms real customer reservations persistently in SQLite using atomic transactions.
     * Acquires fine-grained in-memory locks in strict sorted order to eliminate deadlock (PRD §8.6).
     */
    public Booking bookSeats(int userId, int showId, List<Seat> seats) throws SQLException {
        if (seats == null || seats.isEmpty()) {
            throw new IllegalArgumentException("No seats selected for booking.");
        }

        // Collect seat codes and sort them to ensure consistent lock acquisition order
        List<String> seatCodes = new ArrayList<>();
        for (Seat s : seats) {
            seatCodes.add(showId + ":" + s.getSeatId());
        }

        lockManager.lockSeats(seatCodes);
        try {
            // Execute atomic SQLite transaction
            return bookingDAO.createBooking(userId, showId, seats);
        } finally {
            lockManager.unlockSeats(seatCodes);
        }
    }

    public List<Booking> getUserBookings(int userId) throws SQLException {
        return bookingDAO.getBookingsByUser(userId);
    }

    public boolean cancelBooking(int bookingId, int userId) throws SQLException {
        return bookingDAO.cancelBooking(bookingId, userId);
    }

    /**
     * Executes the educational concurrency race condition simulation (PRD Section 9).
     */
    public SimulationResult runConcurrencySimulation(int numThreads, String targetSeatCode, boolean isSynchronized) {
        return simulator.runContentionExperiment(numThreads, targetSeatCode, isSynchronized);
    }

    public BookingSimulator getSimulator() {
        return simulator;
    }
}

