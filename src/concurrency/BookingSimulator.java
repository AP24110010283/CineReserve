package concurrency;

import model.Seat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Coordinates and executes genuine multithreaded booking contention experiments (PRD §9.2).
 * Uses CountDownLatch to release threads at the exact same instant.
 */
public class BookingSimulator {

    private final SimulationLogger logger = new SimulationLogger();

    public SimulationLogger getLogger() {
        return logger;
    }

    /**
     * Executes the concurrency experiment with N concurrent threads targeting a single seat.
     */
    public SimulationResult runContentionExperiment(int numThreads, String targetSeatCode, boolean isSynchronized) {
        logger.clear();
        String modeName = isSynchronized ? "SYNCHRONIZED (Safe)" : "UNSYNCHRONIZED (Intentionally Unsafe)";
        logger.log("Simulator", String.format("=== INITIALIZING %s SIMULATION ===", modeName));
        logger.log("Simulator", String.format("Parameters: %d concurrent user threads, Target Seat: %s", numThreads, targetSeatCode));

        // 1. Prepare clean in-memory inventory with exactly 1 available seat
        SeatInventory inventory = new SeatInventory();
        Seat targetSeat = new Seat(101, 1, "G", 8, "REGULAR", 220.0, 1.4, 12.2);
        targetSeat.setAvailable(true);
        inventory.addSeat(targetSeat);

        // 2. Setup thread coordination latches
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(numThreads);

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<BookingTask> tasks = new ArrayList<>();

        for (int i = 1; i <= numThreads; i++) {
            String userName = "User_" + i;
            BookingTask task = new BookingTask(
                    i, i, userName, targetSeatCode, isSynchronized,
                    inventory, logger, startGate, endGate
            );
            tasks.add(task);
            executor.execute(task);
        }

        long overallStartTime = System.currentTimeMillis();
        logger.log("Simulator", "All threads ready at gate. TRIGGERING SIMULTANEOUS RELEASE...");

        // 3. Drop starting gate to fire all threads concurrently
        startGate.countDown();

        try {
            // Await completion of all threads with safety timeout
            boolean finished = endGate.await(10, TimeUnit.SECONDS);
            if (!finished) {
                logger.log("Simulator", "WARNING: Simulation timed out waiting for threads.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.log("Simulator", "Simulation interrupted.");
        } finally {
            executor.shutdown();
        }

        long totalDurationMs = System.currentTimeMillis() - overallStartTime;

        // 4. Measure Actual Results (PRD §9.3)
        int successfulClaims = 0;
        int failedClaims = 0;
        List<Integer> winningUsers = new ArrayList<>();

        for (BookingTask task : tasks) {
            if (task.isSuccess()) {
                successfulClaims++;
                winningUsers.add(task.getUserId());
            } else {
                failedClaims++;
            }
        }

        // Duplicate claims calculation: if more than 1 thread succeeded on the same physical seat
        int duplicateClaims = Math.max(0, successfulClaims - 1);

        logger.log("Simulator", "=== SIMULATION FINISHED ===");
        logger.log("Simulator", String.format("Summary: Total=%d | Success=%d | Failed=%d | DUPLICATES=%d | Time=%dms",
                numThreads, successfulClaims, failedClaims, duplicateClaims, totalDurationMs));

        return new SimulationResult(
                modeName,
                targetSeatCode,
                numThreads,
                successfulClaims,
                failedClaims,
                duplicateClaims,
                totalDurationMs,
                winningUsers,
                logger.getEntries()
        );
    }
}

