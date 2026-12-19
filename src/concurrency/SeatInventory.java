package concurrency;

import model.Seat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Shared in-memory seat inventory for the multithreaded booking engine and Concurrency Lab.
 * Implements both intentionally unsynchronized (unsafe) and synchronized (safe) booking routines
 * as specified in PRD Section 8.1, 8.3, and 8.4.
 */
public class SeatInventory {

    private final Map<String, Seat> inventory = new ConcurrentHashMap<>();
    private final SeatLockManager lockManager = new SeatLockManager();

    // Tracking claims per seat for race condition detection in simulations
    private final Map<String, List<Integer>> seatClaimants = new ConcurrentHashMap<>();

    public SeatInventory() {}

    public void addSeat(Seat seat) {
        inventory.put(seat.getSeatCode(), seat);
        seatClaimants.put(seat.getSeatCode(), new ArrayList<>());
    }

    public void resetSeat(String seatCode, boolean available) {
        Seat seat = inventory.get(seatCode);
        if (seat != null) {
            seat.setAvailable(available);
        }
        List<Integer> claimants = seatClaimants.get(seatCode);
        if (claimants != null) {
            synchronized (claimants) {
                claimants.clear();
            }
        }
    }

    public Seat getSeat(String seatCode) {
        return inventory.get(seatCode);
    }

    /**
     * UNINTENTIONALLY UNSYNCHRONIZED (PRD §8.3):
     * Deliberately uncoordinated check-then-act with an artificial 100ms window
     * to simulate real-world propagation latency and demonstrate race conditions.
     * SAFETY BOUNDARY: Purely for in-memory simulation; never writes to database.
     */
    public boolean bookWithoutSynchronization(String seatCode, int userId) {
        Seat seat = inventory.get(seatCode);
        if (seat == null) return false;

        if (seat.isAvailable()) {
            try {
                // Artificial delay to widen the critical section window
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }

            // Both threads will reach here and claim the seat
            seat.setAvailable(false);
            recordClaimant(seatCode, userId);
            return true;
        }
        return false;
    }

    /**
     * SYNCHRONIZED BOOKING IMPLEMENTATION (PRD §8.4):
     * Atomic verification, state mutation, and claim recording protected
     * by fine-grained per-seat ReentrantLock. Guarantees exactly 1 winner.
     */
    public boolean bookWithSynchronization(String seatCode, int userId) {
        Seat seat = inventory.get(seatCode);
        if (seat == null) return false;

        ReentrantLock lock = lockManager.getLock(seatCode);
        lock.lock();
        try {
            if (seat.isAvailable()) {
                // Simulate processing time inside protected critical section
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
                seat.setAvailable(false);
                recordClaimant(seatCode, userId);
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    private void recordClaimant(String seatCode, int userId) {
        List<Integer> list = seatClaimants.get(seatCode);
        if (list != null) {
            synchronized (list) {
                list.add(userId);
            }
        }
    }

    public List<Integer> getClaimants(String seatCode) {
        List<Integer> list = seatClaimants.get(seatCode);
        if (list == null) return new ArrayList<>();
        synchronized (list) {
            return new ArrayList<>(list);
        }
    }
}

