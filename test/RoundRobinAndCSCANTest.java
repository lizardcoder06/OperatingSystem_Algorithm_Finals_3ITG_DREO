package test;

import cpu.CPUGanttBlock;
import cpu.CPUScheduleResult;
import cpu.Process;
import cpu.RoundRobin;
import disk.CSCAN;
import disk.DiskDirection;
import disk.DiskScheduleResult;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 *
 *
 *
 *
 * Student guide:
 * Runs direct regression checks for Round Robin and C-SCAN without opening Swing.
 * How the code works: 
 * main() verifies expected CPU intervals and averages, then disk routes and movement totals. block()
 * compares a timeline interval; close() compares decimal values with a tolerance; check() throws
 * AssertionError if a condition is false. A try/catch confirms an out-of-range disk request is
 * rejected.
 * File connections: 
 * Calls RoundRobin and CSCAN directly. Reads CPUScheduleResult, CPUGanttBlock, DiskScheduleResult, and
 * DiskDirection. A passing run prints a success message; a failed check stops execution with an error.
 */
public class RoundRobinAndCSCANTest {
    public static void main(String[] args) {
        RoundRobin rr = new RoundRobin(2);
        CPUScheduleResult result = rr.schedule(Arrays.asList(
                new Process("P1", 0, 4), new Process("P2", 2, 1), new Process("P3", 7, 1)));
        List<CPUGanttBlock> timeline = result.getTimeline();
        check(timeline.size() == 5, "RR block count");
        block(timeline.get(0), "P1", 0, 2);
        block(timeline.get(1), "P2", 2, 3);
        block(timeline.get(2), "P1", 3, 5);
        block(timeline.get(3), "IDLE", 5, 7);
        block(timeline.get(4), "P3", 7, 8);
        check(result.getTotalIdleTime() == 2 && result.getTotalBusyTime() == 6, "RR idle and busy time");
        close(result.getAverageWaitingTime(), 1.0 / 3, "RR waiting time");
        close(result.getAverageResponseTime(), 0, "RR response time");
        close(result.getCpuUtilization(), 75, "RR utilization");
        close(result.getThroughput(), 3.0 / 8, "RR throughput");

        CPUScheduleResult ties = rr.schedule(Arrays.asList(new Process("P10", 0, 1), new Process("P2", 0, 1)));
        block(ties.getTimeline().get(0), "P2", 0, 1);
        block(ties.getTimeline().get(1), "P10", 1, 2);
        CPUScheduleResult repeated = rr.schedule(result.getCompletedProcesses());
        check(repeated.getTotalSimulationTime() == 8, "RR rescheduling completed processes");

        CSCAN cscan = new CSCAN();
        DiskScheduleResult high = cscan.schedule(50, Arrays.asList(0, 199, 50, 50, 20), 200, DiskDirection.HIGH);
        check(high.getSeekSequence().equals(Arrays.asList(50, 50, 50, 199, 0, 0, 20)), "C-SCAN high path");
        check(high.getTotalHeadMovement() == 368, "C-SCAN high movement");
        close(high.getAverageSeekDistance(), 368.0 / 5, "C-SCAN average");
        check(high.getSteps().get(3).getDescription().contains("Return jump"), "C-SCAN jump recorded");
        DiskScheduleResult low = cscan.schedule(0, Arrays.asList(0, 199, 100, 100), 200, DiskDirection.LOW);
        check(low.getSeekSequence().equals(Arrays.asList(0, 0, 199, 199, 100, 100)), "C-SCAN low boundary path");
        check(low.getTotalHeadMovement() == 298, "C-SCAN low movement");
        try {
            cscan.schedule(0, Collections.singletonList(200), 200, DiskDirection.HIGH);
            throw new AssertionError("C-SCAN should reject out-of-range requests");
        } catch (IllegalArgumentException expected) {
            // Expected validation failure.
        }
        System.out.println("Round Robin and C-SCAN verification passed");
    }

    private static void block(CPUGanttBlock block, String pid, int start, int end) {
        check(block.getProcessId().equals(pid) && block.getStartTime() == start && block.getEndTime() == end,
                "Unexpected RR block: " + block);
    }

    private static void close(double actual, double expected, String message) {
        check(Math.abs(actual - expected) < 0.000001, message + ": " + actual);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}