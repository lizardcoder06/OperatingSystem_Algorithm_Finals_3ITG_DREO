package test;

import cpu.CPUGanttBlock;
import cpu.CPUScheduleResult;
import cpu.Process;
import cpu.SJFNonPreemptive;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 *
 *
 *
 *
 * Student guide:
 * Runs automated checks of SJF without opening the graphical application.
 * How the code works: 
 * main() calls the testSJF... methods. Each test arranges inputs, calls schedule(), and compares
 * actual results with expected values. assertTrue(), assertEquals(), and assertDoubleEquals() throw
 * AssertionError on failure. Floating-point checks allow a small tolerance. The performance check runs
 * 10,000 processes and requires under one second, which depends on the computer.
 * File connections: 
 * Calls SJFNonPreemptive directly and inspects Process, CPUGanttBlock, and CPUScheduleResult. It has
 * its own main() and uses ordinary Java helpers rather than a JUnit dependency.
 */
public class AlgorithmVerificationTest {

    public static void main(String[] args) {
        System.out.println("Starting SJF Non-Preemptive Verification Tests...");

        testSJFStandardCase();
        testSJFWithIdlePeriods();
        testSJFTieBreakArrivalTime();
        testSJFTieBreakNumericPID();
        testSJFTieBreakMultidigitPID();
        testSJFTieBreakAlphabeticalPID();
        testSJFUnsortedInputProcesses();
        testSJFSingleProcessWithIdle();
        testSJFSimultaneousArrivals();
        testSJFEmptyAndNullInputs();
        testSJFDefensiveCopy();
        testSJFHighVolumePerformance();

        System.out.println("\nAll SJF Non-Preemptive verification tests passed successfully!");
    }

    private static void testSJFStandardCase() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        List<Process> processes = Arrays.asList(
                new Process("P1", 0, 5, 2),
                new Process("P2", 1, 3, 1),
                new Process("P3", 2, 8, 4),
                new Process("P4", 3, 6, 3)
        );

        CPUScheduleResult result = scheduler.schedule(processes);

        assertTrue(result != null, "Result should not be null");
        List<CPUGanttBlock> timeline = result.getTimeline();
        assertEquals(4, timeline.size(), "Timeline block count");

        // P1 runs [0, 5]
        assertEquals("P1", timeline.get(0).getProcessId(), "Block 0 PID");
        assertEquals(0, timeline.get(0).getStartTime(), "Block 0 Start");
        assertEquals(5, timeline.get(0).getEndTime(), "Block 0 End");

        // P2 runs [5, 8]
        assertEquals("P2", timeline.get(1).getProcessId(), "Block 1 PID");
        assertEquals(5, timeline.get(1).getStartTime(), "Block 1 Start");
        assertEquals(8, timeline.get(1).getEndTime(), "Block 1 End");

        // P4 runs [8, 14]
        assertEquals("P4", timeline.get(2).getProcessId(), "Block 2 PID");
        assertEquals(8, timeline.get(2).getStartTime(), "Block 2 Start");
        assertEquals(14, timeline.get(2).getEndTime(), "Block 2 End");

        // P3 runs [14, 22]
        assertEquals("P3", timeline.get(3).getProcessId(), "Block 3 PID");
        assertEquals(14, timeline.get(3).getStartTime(), "Block 3 Start");
        assertEquals(22, timeline.get(3).getEndTime(), "Block 3 End");

        // Summary metrics
        assertEquals(22, result.getTotalSimulationTime(), "Total simulation time");
        assertEquals(22, result.getTotalBusyTime(), "Total busy time");
        assertEquals(0, result.getTotalIdleTime(), "Total idle time");
        assertDoubleEquals(10.75, result.getAverageTurnaroundTime(), 0.001, "Average turnaround time");
        assertDoubleEquals(5.25, result.getAverageWaitingTime(), 0.001, "Average waiting time");
        assertDoubleEquals(5.25, result.getAverageResponseTime(), 0.001, "Average response time");
        assertDoubleEquals(100.0, result.getCpuUtilization(), 0.001, "CPU utilization");
        assertDoubleEquals(4.0 / 22.0, result.getThroughput(), 0.001, "Throughput");

        System.out.println("[PASS] testSJFStandardCase");
    }

    private static void testSJFWithIdlePeriods() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        List<Process> processes = Arrays.asList(
                new Process("P1", 2, 3),
                new Process("P2", 7, 2),
                new Process("P3", 7, 1)
        );

        CPUScheduleResult result = scheduler.schedule(processes);

        List<CPUGanttBlock> timeline = result.getTimeline();
        assertEquals(5, timeline.size(), "Timeline block count with idle");

        // IDLE [0, 2]
        assertTrue(timeline.get(0).isIdle(), "Block 0 is IDLE");
        assertEquals(0, timeline.get(0).getStartTime(), "Block 0 Start");
        assertEquals(2, timeline.get(0).getEndTime(), "Block 0 End");

        // P1 [2, 5]
        assertEquals("P1", timeline.get(1).getProcessId(), "Block 1 PID");
        assertEquals(2, timeline.get(1).getStartTime(), "Block 1 Start");
        assertEquals(5, timeline.get(1).getEndTime(), "Block 1 End");

        // IDLE [5, 7]
        assertTrue(timeline.get(2).isIdle(), "Block 2 is IDLE");
        assertEquals(5, timeline.get(2).getStartTime(), "Block 2 Start");
        assertEquals(7, timeline.get(2).getEndTime(), "Block 2 End");

        // P3 [7, 8] (SJF: burst 1 < burst 2)
        assertEquals("P3", timeline.get(3).getProcessId(), "Block 3 PID");
        assertEquals(7, timeline.get(3).getStartTime(), "Block 3 Start");
        assertEquals(8, timeline.get(3).getEndTime(), "Block 3 End");

        // P2 [8, 10]
        assertEquals("P2", timeline.get(4).getProcessId(), "Block 4 PID");
        assertEquals(8, timeline.get(4).getStartTime(), "Block 4 Start");
        assertEquals(10, timeline.get(4).getEndTime(), "Block 4 End");

        assertEquals(10, result.getTotalSimulationTime(), "Total simulation time");
        assertEquals(6, result.getTotalBusyTime(), "Total busy time");
        assertEquals(4, result.getTotalIdleTime(), "Total idle time");
        assertDoubleEquals(60.0, result.getCpuUtilization(), 0.001, "CPU utilization");
        assertDoubleEquals(0.3, result.getThroughput(), 0.001, "Throughput");

        System.out.println("[PASS] testSJFWithIdlePeriods");
    }

    private static void testSJFTieBreakArrivalTime() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        List<Process> processes = Arrays.asList(
                new Process("P1", 0, 4),
                new Process("P2", 2, 3),
                new Process("P3", 1, 3)
        );

        CPUScheduleResult result = scheduler.schedule(processes);
        List<CPUGanttBlock> timeline = result.getTimeline();

        // P1 [0, 4], then P3 arrives at 1 earlier than P2 at 2 (both burst 3) -> P3 [4, 7], P2 [7, 10]
        assertEquals("P1", timeline.get(0).getProcessId(), "Block 0");
        assertEquals("P3", timeline.get(1).getProcessId(), "Block 1 should be P3 due to earlier arrival");
        assertEquals("P2", timeline.get(2).getProcessId(), "Block 2 should be P2");

        System.out.println("[PASS] testSJFTieBreakArrivalTime");
    }

    private static void testSJFTieBreakNumericPID() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        List<Process> processes = Arrays.asList(
                new Process("P3", 0, 2),
                new Process("P1", 0, 2),
                new Process("P2", 0, 2)
        );

        CPUScheduleResult result = scheduler.schedule(processes);
        List<CPUGanttBlock> timeline = result.getTimeline();

        assertEquals("P1", timeline.get(0).getProcessId(), "Block 0 PID 1");
        assertEquals("P2", timeline.get(1).getProcessId(), "Block 1 PID 2");
        assertEquals("P3", timeline.get(2).getProcessId(), "Block 2 PID 3");

        System.out.println("[PASS] testSJFTieBreakNumericPID");
    }

    private static void testSJFTieBreakMultidigitPID() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        List<Process> processes = Arrays.asList(
                new Process("P10", 0, 2),
                new Process("P2", 0, 2),
                new Process("P1", 0, 2)
        );

        CPUScheduleResult result = scheduler.schedule(processes);
        List<CPUGanttBlock> timeline = result.getTimeline();

        assertEquals("P1", timeline.get(0).getProcessId(), "P1 should run first (1 < 2 < 10)");
        assertEquals("P2", timeline.get(1).getProcessId(), "P2 should run second");
        assertEquals("P10", timeline.get(2).getProcessId(), "P10 should run third");

        System.out.println("[PASS] testSJFTieBreakMultidigitPID");
    }

    private static void testSJFTieBreakAlphabeticalPID() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        // Non-numeric PIDs fallback to alphabetical PID comparison
        List<Process> processes = Arrays.asList(
                new Process("JobB", 0, 3),
                new Process("JobA", 0, 3)
        );

        CPUScheduleResult result = scheduler.schedule(processes);
        List<CPUGanttBlock> timeline = result.getTimeline();

        assertEquals("JobA", timeline.get(0).getProcessId(), "JobA should run first alphabetically");
        assertEquals("JobB", timeline.get(1).getProcessId(), "JobB should run second");

        System.out.println("[PASS] testSJFTieBreakAlphabeticalPID");
    }

    private static void testSJFUnsortedInputProcesses() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        // Input given in completely out-of-order sequence
        List<Process> processes = Arrays.asList(
                new Process("P4", 3, 6),
                new Process("P1", 0, 5),
                new Process("P3", 2, 8),
                new Process("P2", 1, 3)
        );

        CPUScheduleResult result = scheduler.schedule(processes);
        List<CPUGanttBlock> timeline = result.getTimeline();

        assertEquals("P1", timeline.get(0).getProcessId(), "Block 0 PID");
        assertEquals("P2", timeline.get(1).getProcessId(), "Block 1 PID");
        assertEquals("P4", timeline.get(2).getProcessId(), "Block 2 PID");
        assertEquals("P3", timeline.get(3).getProcessId(), "Block 3 PID");

        System.out.println("[PASS] testSJFUnsortedInputProcesses");
    }

    private static void testSJFSingleProcessWithIdle() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        List<Process> processes = Collections.singletonList(new Process("P1", 5, 4));

        CPUScheduleResult result = scheduler.schedule(processes);
        List<CPUGanttBlock> timeline = result.getTimeline();

        assertEquals(2, timeline.size(), "Single process with initial idle");
        assertTrue(timeline.get(0).isIdle(), "Initial idle");
        assertEquals(0, timeline.get(0).getStartTime(), "Idle start");
        assertEquals(5, timeline.get(0).getEndTime(), "Idle end");
        assertEquals("P1", timeline.get(1).getProcessId(), "P1 id");
        assertEquals(5, timeline.get(1).getStartTime(), "P1 start");
        assertEquals(9, timeline.get(1).getEndTime(), "P1 end");

        assertEquals(9, result.getTotalSimulationTime(), "Total sim time");
        assertEquals(4, result.getTotalBusyTime(), "Total busy time");
        assertEquals(5, result.getTotalIdleTime(), "Total idle time");

        System.out.println("[PASS] testSJFSingleProcessWithIdle");
    }

    private static void testSJFSimultaneousArrivals() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        List<Process> processes = Arrays.asList(
                new Process("P1", 0, 10),
                new Process("P2", 0, 1),
                new Process("P3", 0, 5)
        );

        CPUScheduleResult result = scheduler.schedule(processes);
        List<CPUGanttBlock> timeline = result.getTimeline();

        assertEquals("P2", timeline.get(0).getProcessId(), "P2 burst 1");
        assertEquals("P3", timeline.get(1).getProcessId(), "P3 burst 5");
        assertEquals("P1", timeline.get(2).getProcessId(), "P1 burst 10");

        System.out.println("[PASS] testSJFSimultaneousArrivals");
    }

    private static void testSJFEmptyAndNullInputs() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();

        CPUScheduleResult resNull = scheduler.schedule(null);
        assertTrue(resNull != null, "Result should not be null for null input");
        assertEquals(0, resNull.getTimeline().size(), "Timeline empty");
        assertEquals(0, resNull.getCompletedProcesses().size(), "Completed empty");

        CPUScheduleResult resEmpty = scheduler.schedule(Collections.emptyList());
        assertTrue(resEmpty != null, "Result should not be null for empty input");
        assertEquals(0, resEmpty.getTimeline().size(), "Timeline empty");

        List<Process> nullList = new ArrayList<>();
        nullList.add(null);
        CPUScheduleResult resAllNull = scheduler.schedule(nullList);
        assertTrue(resAllNull != null, "Result should not be null for list with nulls");
        assertEquals(0, resAllNull.getTimeline().size(), "Timeline empty");

        System.out.println("[PASS] testSJFEmptyAndNullInputs");
    }

    private static void testSJFDefensiveCopy() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        Process original = new Process("P1", 0, 5);
        List<Process> list = Collections.singletonList(original);

        CPUScheduleResult result = scheduler.schedule(list);
        assertEquals(5, original.getRemainingTime(), "Original process remaining time must not be mutated");
        assertEquals(-1, original.getFirstExecutionTime(), "Original firstExecutionTime must not be mutated");
        assertEquals(0, original.getCompletionTime(), "Original completionTime must not be mutated");

        Process completed = result.getCompletedProcesses().get(0);
        assertEquals(0, completed.getRemainingTime(), "Completed process remaining time is 0");
        assertEquals(5, completed.getCompletionTime(), "Completed process completion time is 5");

        System.out.println("[PASS] testSJFDefensiveCopy");
    }

    private static void testSJFHighVolumePerformance() {
        SJFNonPreemptive scheduler = new SJFNonPreemptive();
        int count = 10000;
        List<Process> processes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            processes.add(new Process("P" + (i + 1), i % 100, (i % 20) + 1));
        }

        long start = System.currentTimeMillis();
        CPUScheduleResult result = scheduler.schedule(processes);
        long elapsed = System.currentTimeMillis() - start;

        assertTrue(result != null, "Result should not be null");
        assertEquals(count, result.getCompletedProcesses().size(), "All processes completed");
        assertTrue(elapsed < 1000, "Should execute 10k processes in under 1 second (actual: " + elapsed + "ms)");

        System.out.println("[PASS] testSJFHighVolumePerformance (" + elapsed + "ms for 10k processes)");
    }

    private static void assertTrue(boolean condition, String testName) {
        if (!condition) {
            throw new AssertionError("FAILED: " + testName);
        }
    }

    private static void assertEquals(Object expected, Object actual, String testName) {
        if (expected == null && actual == null) return;
        if (expected == null || !expected.equals(actual)) {
            throw new AssertionError("FAILED: " + testName + " | Expected: " + expected + ", Actual: " + actual);
        }
    }

    private static void assertDoubleEquals(double expected, double actual, double delta, String testName) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError("FAILED: " + testName + " | Expected: " + expected + ", Actual: " + actual);
        }
    }
}
