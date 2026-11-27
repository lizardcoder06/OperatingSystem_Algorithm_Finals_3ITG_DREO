package cpu;

/**
 * Model representing an execution interval (burst or idle slice) on the CPU Gantt chart.
 *
 * Use:
 * - One block = one continuous slice of CPU time, either running a process (e.g. "P1" from 0 to 5)
 *   or sitting idle ("IDLE") because no process had arrived yet.
 *
 * Connections:
 * - Created by the CPU algorithms ({@link SJFNonPreemptive}, {@link RoundRobin}) while they simulate.
 * - Collected into the timeline list of {@link CPUScheduleResult}.
 * - Converted by ui.CPUSchedulingPanel into ui.GanttChartPanel.GanttBlock objects so the
 *   Gantt chart can draw them (the UI keeps its own copy so it never depends on algorithm internals).
 *
 *
 *
 *
 * Student guide:
 * Stores one uninterrupted CPU time interval, either a process run or an idle gap.
 * How the code works: 
 * The constructor stores a label, start time, end time, and idle flag. processBlock() and idleBlock()
 * are factory helpers: named methods that create the appropriate kind of block. Getters expose the
 * interval; getDuration() returns end minus start; toString() formats it for debugging.
 * File connections: 
 * SJFNonPreemptive and RoundRobin create blocks and place them in CPUScheduleResult.
 * CPUSchedulingPanel translates these blocks for GanttChartPanel to draw. A Round Robin process can
 * produce several separate blocks.
 */
public class CPUGanttBlock {

    private final String processId;
    private final int startTime;
    private final int endTime;
    private final boolean isIdle;

    public CPUGanttBlock(String processId, int startTime, int endTime, boolean isIdle) {
        this.processId = processId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isIdle = isIdle;
    }

    /** Factory for a block where the given process is running on the CPU. */
    public static CPUGanttBlock processBlock(String processId, int startTime, int endTime) {
        return new CPUGanttBlock(processId, startTime, endTime, false);
    }

    /** Factory for a block where the CPU is idle (no process ready). */
    public static CPUGanttBlock idleBlock(int startTime, int endTime) {
        return new CPUGanttBlock("IDLE", startTime, endTime, true);
    }

    public String getProcessId() {
        return processId;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public boolean isIdle() {
        return isIdle;
    }

    /** Length of the block in time units (endTime - startTime). */
    public int getDuration() {
        return endTime - startTime;
    }

    @Override
    public String toString() {
        return String.format("[%d - %d: %s]", startTime, endTime, isIdle ? "IDLE" : processId);
    }
}
