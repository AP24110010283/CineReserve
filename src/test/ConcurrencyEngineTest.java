package test;

import concurrency.BookingSimulator;
import concurrency.SeatInventory;
import concurrency.SeatLockManager;
import concurrency.SimulationResult;
import database.BookingDAO;
import database.DBConnection;
import model.Booking;
import model.Seat;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

/**
 * Multithreading test suite executing experiments 1 through 5 from PRD Section 15.
 * All results are measured from genuine thread execution, never predetermined.
 */
public class ConcurrencyEngineTest {

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("   CineSeat: Multithreaded Engine & Concurrency Test Suite     ");
        System.out.println("   Executing PRD §15 Multithreading Test Experiments           ");
        System.out.println("===============================================================");

        BookingSimulator simulator = new BookingSimulator();

        // ---------------------------------------------------------------------
        // Experiment 1: Unsynchronized Contention (PRD §15.1)
        // 10 threads target 1 seat without synchronization
        // Expected: Demonstrate possibility of race condition / duplicate claims
        // ---------------------------------------------------------------------
        System.out.println("\n[Test 1/5] Running Unsynchronized Contention Experiment (10 threads -> 1 seat)...");
        SimulationResult unsyncResult = simulator.runContentionExperiment(10, "G8", false);
        System.out.println("  -> Total Requests: " + unsyncResult.getTotalRequests());
        System.out.println("  -> Successful Claims: " + unsyncResult.getSuccessfulClaims());
        System.out.println("  -> Failed Claims: " + unsyncResult.getFailedClaims());
        System.out.println("  -> Duplicate Claims: " + unsyncResult.getDuplicateClaims());
        System.out.println("  -> Has Race Condition: " + unsyncResult.hasRaceCondition());
        assert unsyncResult.getSuccessfulClaims() > 1 : "Expected multiple successful claims in unsynchronized execution!";
        System.out.println("  ✓ Experiment 1 Passed: Race condition successfully demonstrated with " +
                unsyncResult.getDuplicateClaims() + " duplicate claims.");

        // ---------------------------------------------------------------------
        // Experiment 2: Synchronized Contention (PRD §15.2)
        // 10 threads target 1 seat with synchronization
        // Expected: Exactly one successful reservation, zero duplicates
        // ---------------------------------------------------------------------
        System.out.println("\n[Test 2/5] Running Synchronized Contention Experiment (10 threads -> 1 seat)...");
        SimulationResult syncResult = simulator.runContentionExperiment(10, "G8", true);
        System.out.println("  -> Total Requests: " + syncResult.getTotalRequests());
        System.out.println("  -> Successful Claims: " + syncResult.getSuccessfulClaims());
        System.out.println("  -> Failed Claims: " + syncResult.getFailedClaims());
        System.out.println("  -> Duplicate Claims: " + syncResult.getDuplicateClaims());
        assert syncResult.getSuccessfulClaims() == 1 : "Expected exactly 1 successful claim in synchronized execution!";
        assert syncResult.getDuplicateClaims() == 0 : "Expected 0 duplicate claims in synchronized execution!";
        assert syncResult.getFailedClaims() == 9 : "Expected 9 failed claims!";
        System.out.println("  ✓ Experiment 2 Passed: Exactly 1 winner, 0 duplicates, 9 correctly rejected.");

        // ---------------------------------------------------------------------
        // Experiment 3: Independent Seats (PRD §15.3)
        // 10 threads target 10 different available seats concurrently
        // Expected: All 10 reservations succeed independently without deadlock
        // ---------------------------------------------------------------------
        System.out.println("\n[Test 3/5] Running Independent Seats Experiment (10 threads -> 10 unique seats)...");
        SeatInventory independentInventory = new SeatInventory();
        for (int i = 1; i <= 10; i++) {
            Seat s = new Seat(i, 1, "A", i, "PREMIUM", 300.0, (i - 6.5) * 0.8, 5.0);
            s.setAvailable(true);
            independentInventory.addSeat(s);
        }

        CountDownLatch indepStart = new CountDownLatch(1);
        CountDownLatch indepEnd = new CountDownLatch(10);
        ExecutorService indepExecutor = Executors.newFixedThreadPool(10);
        List<Boolean> indepResults = Collections.synchronizedList(new ArrayList<>());

        for (int i = 1; i <= 10; i++) {
            final int seatNum = i;
            indepExecutor.execute(() -> {
                try {
                    indepStart.await();
                    boolean ok = independentInventory.bookWithSynchronization("A" + seatNum, seatNum);
                    indepResults.add(ok);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    indepEnd.countDown();
                }
            });
        }

        indepStart.countDown();
        try {
            indepEnd.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        indepExecutor.shutdown();

        long successCount = indepResults.stream().filter(b -> b).count();
        System.out.println("  -> Successful Independent Bookings: " + successCount + " / 10");
        assert successCount == 10 : "Expected all 10 independent seat reservations to succeed!";
        System.out.println("  ✓ Experiment 3 Passed: All 10 independent seats reserved simultaneously without blocking.");

        // ---------------------------------------------------------------------
        // Experiment 4: Repeated Synchronized Runs (PRD §15.5)
        // Repeat synchronized single-seat experiment 5 times
        // Expected: Exactly 1 success per run every single time
        // ---------------------------------------------------------------------
        System.out.println("\n[Test 4/5] Running Repeated Synchronized Verification (5 consecutive runs of 10 threads)...");
        for (int run = 1; run <= 5; run++) {
            SimulationResult r = simulator.runContentionExperiment(10, "G8", true);
            assert r.getSuccessfulClaims() == 1 : "Run " + run + " failed: success was " + r.getSuccessfulClaims();
            assert r.getDuplicateClaims() == 0 : "Run " + run + " had duplicates!";
            System.out.println("     Run #" + run + ": 1 winner, 0 duplicates (" + r.getExecutionDurationMs() + "ms)");
        }
        System.out.println("  ✓ Experiment 4 Passed: 100% deterministic mutual exclusion across repeated executions.");

        // ---------------------------------------------------------------------
        // Experiment 5: Overlapping Multi-Seat Requests on SQLite Transactions (PRD §15.4 & §8.5)
        // Two concurrent threads request overlapping seats (Thread A: A1, A2; Thread B: A2, A3)
        // Expected: No duplicate confirmed reservations or partial multi-seat bookings!
        // ---------------------------------------------------------------------
        System.out.println("\n[Test 5/5] Running Overlapping Multi-Seat Transaction Protection Test on SQLite...");
        try {
            DBConnection.initializeDatabase();
            BookingDAO dao = new BookingDAO();

            // Prepare overlapping seat lists for Show 3
            Seat seatA1 = new Seat(1, 1, "A", 1, "PREMIUM", 300.0, -4.6, 5.0);
            Seat seatA2 = new Seat(2, 1, "A", 2, "PREMIUM", 300.0, -3.8, 5.0);
            Seat seatA3 = new Seat(3, 1, "A", 3, "PREMIUM", 300.0, -3.0, 5.0);

            List<Seat> batchA = List.of(seatA1, seatA2); // Requests A1, A2
            List<Seat> batchB = List.of(seatA2, seatA3); // Requests A2, A3 (A2 overlaps!)

            CountDownLatch txStart = new CountDownLatch(1);
            CountDownLatch txEnd = new CountDownLatch(2);
            List<String> outcomes = Collections.synchronizedList(new ArrayList<>());

            ExecutorService txExecutor = Executors.newFixedThreadPool(2);

            // Thread 1
            txExecutor.execute(() -> {
                try {
                    txStart.await();
                    Booking b = dao.createBooking(2, 3, batchA);
                    outcomes.add("Thread 1: SUCCESS (" + b.getBookingReference() + ")");
                } catch (Exception e) {
                    outcomes.add("Thread 1: REJECTED (" + e.getMessage() + ")");
                } finally {
                    txEnd.countDown();
                }
            });

            // Thread 2
            txExecutor.execute(() -> {
                try {
                    txStart.await();
                    Booking b = dao.createBooking(3, 3, batchB);
                    outcomes.add("Thread 2: SUCCESS (" + b.getBookingReference() + ")");
                } catch (Exception e) {
                    outcomes.add("Thread 2: REJECTED (" + e.getMessage() + ")");
                } finally {
                    txEnd.countDown();
                }
            });

            txStart.countDown();
            txEnd.await(6, TimeUnit.SECONDS);
            txExecutor.shutdown();

            for (String out : outcomes) {
                System.out.println("  -> " + out);
            }

            // Exactly 1 must have succeeded and 1 must have failed due to contention on A2
            long txSuccessCount = outcomes.stream().filter(s -> s.contains("SUCCESS")).count();
            long txRejectCount = outcomes.stream().filter(s -> s.contains("REJECTED")).count();

            assert txSuccessCount == 1 : "Expected exactly 1 transaction to succeed!";
            assert txRejectCount == 1 : "Expected exactly 1 transaction to be rolled back/rejected!";
            System.out.println("  ✓ Experiment 5 Passed: Overlapping multi-seat contention prevented; 1 atomic booking succeeded and 1 rolled back cleanly.");

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Database overlapping transaction test failed!", e);
        }

        System.out.println("\n===============================================================");
        System.out.println("   ALL 5 MULTITHREADING EXPERIMENTS PASSED SUCCESSFULLY!       ");
        System.out.println("===============================================================");
    }
}

