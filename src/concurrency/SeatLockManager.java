package concurrency;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Manages fine-grained per-seat locks to prevent unnecessary blocking between
 * independent seat reservations, and enforces consistent acquisition ordering
 * to avoid deadlocks (PRD §8.4 & §8.6).
 */
public class SeatLockManager {

    private final ConcurrentHashMap<String, ReentrantLock> seatLocks = new ConcurrentHashMap<>();

    public ReentrantLock getLock(String seatId) {
        return seatLocks.computeIfAbsent(seatId, k -> new ReentrantLock(true)); // Fair lock
    }

    /**
     * Acquires locks for multiple seats in strict alphabetical/lexicographical order
     * to eliminate circular wait and prevent deadlocks (PRD §8.6).
     */
    public void lockSeats(List<String> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) return;

        List<String> sortedIds = new ArrayList<>(seatIds);
        Collections.sort(sortedIds);

        for (String id : sortedIds) {
            getLock(id).lock();
        }
    }

    /**
     * Releases locks for multiple seats in reverse order.
     */
    public void unlockSeats(List<String> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) return;

        List<String> sortedIds = new ArrayList<>(seatIds);
        Collections.sort(sortedIds, Collections.reverseOrder());

        for (String id : sortedIds) {
            ReentrantLock lock = seatLocks.get(id);
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}

