package concurrency;

import java.util.concurrent.CountDownLatch;

/**
 * Runnable task representing an individual user attempting to reserve a seat concurrently.
 * Synchronized with CountDownLatch to guarantee genuine simultaneous contention (PRD §8.2 & §9.2).
 */
public class BookingTask implements Runnable {

    private final int taskId;
    private final int userId;
    private final String userName;
    private final String targetSeatCode;
    private final boolean isSynchronized;
    private final SeatInventory inventory;
    private final SimulationLogger logger;
    private final CountDownLatch startGate;
    private final CountDownLatch endGate;

    private boolean success = false;
    private long executionTimeMs = 0;
    private String statusMessage = "";

    public BookingTask(int taskId, int userId, String userName, String targetSeatCode,
                       boolean isSynchronized, SeatInventory inventory, SimulationLogger logger,
                       CountDownLatch startGate, CountDownLatch endGate) {
        this.taskId = taskId;
        this.userId = userId;
        this.userName = userName;
        this.targetSeatCode = targetSeatCode;
        this.isSynchronized = isSynchronized;
        this.inventory = inventory;
        this.logger = logger;
        this.startGate = startGate;
        this.endGate = endGate;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        try {
            // Wait at the gate until all threads are created and released simultaneously
            startGate.await();

            long startTime = System.currentTimeMillis();
            logger.log(threadName, String.format("User #%d (%s) -> ATTEMPTING to book %s [%s]",
                    userId, userName, targetSeatCode, isSynchronized ? "SYNCHRONIZED" : "UNSYNCHRONIZED"));

            if (isSynchronized) {
                success = inventory.bookWithSynchronization(targetSeatCode, userId);
            } else {
                success = inventory.bookWithoutSynchronization(targetSeatCode, userId);
            }

            executionTimeMs = System.currentTimeMillis() - startTime;

            if (success) {
                statusMessage = "SUCCESS: Seat claimed in " + executionTimeMs + "ms";
                logger.log(threadName, String.format("User #%d (%s) -> *** %s ***", userId, userName, statusMessage));
            } else {
                statusMessage = "FAILED: Seat already occupied (rejected in " + executionTimeMs + "ms)";
                logger.log(threadName, String.format("User #%d (%s) -> %s", userId, userName, statusMessage));
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            statusMessage = "INTERRUPTED";
            logger.log(threadName, String.format("User #%d (%s) -> THREAD INTERRUPTED", userId, userName));
        } catch (Exception e) {
            statusMessage = "ERROR: " + e.getMessage();
            logger.log(threadName, String.format("User #%d (%s) -> EXCEPTION: %s", userId, userName, e.getMessage()));
        } finally {
            endGate.countDown();
        }
    }

    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public boolean isSuccess() { return success; }
    public long getExecutionTimeMs() { return executionTimeMs; }
    public String getStatusMessage() { return statusMessage; }
}

