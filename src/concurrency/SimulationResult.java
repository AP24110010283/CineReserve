package concurrency;

import java.util.List;

/**
 * Metric container representing the measured outcome of a concurrency experiment (PRD §9.3).
 */
public class SimulationResult {

    private final String mode;
    private final String targetSeatCode;
    private final int totalRequests;
    private final int successfulClaims;
    private final int failedClaims;
    private final int duplicateClaims;
    private final long executionDurationMs;
    private final List<Integer> winningUserIds;
    private final List<String> logs;

    public SimulationResult(String mode, String targetSeatCode, int totalRequests,
                            int successfulClaims, int failedClaims, int duplicateClaims,
                            long executionDurationMs, List<Integer> winningUserIds, List<String> logs) {
        this.mode = mode;
        this.targetSeatCode = targetSeatCode;
        this.totalRequests = totalRequests;
        this.successfulClaims = successfulClaims;
        this.failedClaims = failedClaims;
        this.duplicateClaims = duplicateClaims;
        this.executionDurationMs = executionDurationMs;
        this.winningUserIds = winningUserIds;
        this.logs = logs;
    }

    public String getMode() { return mode; }
    public String getTargetSeatCode() { return targetSeatCode; }
    public int getTotalRequests() { return totalRequests; }
    public int getSuccessfulClaims() { return successfulClaims; }
    public int getFailedClaims() { return failedClaims; }
    public int getDuplicateClaims() { return duplicateClaims; }
    public long getExecutionDurationMs() { return executionDurationMs; }
    public List<Integer> getWinningUserIds() { return winningUserIds; }
    public List<String> getLogs() { return logs; }

    public boolean hasRaceCondition() {
        return duplicateClaims > 0;
    }
}

