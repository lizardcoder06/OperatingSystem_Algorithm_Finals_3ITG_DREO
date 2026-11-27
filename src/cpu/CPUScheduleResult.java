package cpu;

import java.util.Collections;
import java.util.List;

/**
 * Data model encapsulating the complete output of a CPU scheduling simulation.
 * Contains execution timeline blocks, per-process metrics, and aggregate performance values.
 *
 *
 *
 * Student guide:
 * Packages the complete answer from a CPU simulation into one object.
 * How the code works: 
 * The constructor stores the timeline, completed processes, averages, utilization, throughput, and
 * busy/idle/total time. Getters let callers read these values. Null lists become empty lists. The
 * fields are final, but supplied lists are stored directly and returned by getters, so this is not a
 * deeply immutable object.
 * File connections: 
 * Both implementations of CPUScheduler return this object. It contains CPUGanttBlock and Process
 * lists. CPUSchedulingPanel reads it to fill the chart, result table, and metric labels; tests read it
 * to verify answers.
 */
public class CPUScheduleResult {

    private final List<CPUGanttBlock> timeline;
    private final List<Process> completedProcesses;
    private final double averageTurnaroundTime;
    private final double averageWaitingTime;
    private final double averageResponseTime;
    private final double cpuUtilization;
    private final double throughput;
    private final int totalSimulationTime;
    private final int totalIdleTime;
    private final int totalBusyTime;

    public CPUScheduleResult(List<CPUGanttBlock> timeline,
                              List<Process> completedProcesses,
                              double averageTurnaroundTime,
                              double averageWaitingTime,
                              double averageResponseTime,
                              double cpuUtilization,
                              double throughput,
                              int totalSimulationTime,
                              int totalIdleTime,
                              int totalBusyTime) {
        this.timeline = timeline != null ? timeline : Collections.emptyList();
        this.completedProcesses = completedProcesses != null ? completedProcesses : Collections.emptyList();
        this.averageTurnaroundTime = averageTurnaroundTime;
        this.averageWaitingTime = averageWaitingTime;
        this.averageResponseTime = averageResponseTime;
        this.cpuUtilization = cpuUtilization;
        this.throughput = throughput;
        this.totalSimulationTime = totalSimulationTime;
        this.totalIdleTime = totalIdleTime;
        this.totalBusyTime = totalBusyTime;
    }

    public List<CPUGanttBlock> getTimeline() {
        return timeline;
    }

    public List<Process> getCompletedProcesses() {
        return completedProcesses;
    }

    public double getAverageTurnaroundTime() {
        return averageTurnaroundTime;
    }

    public double getAverageWaitingTime() {
        return averageWaitingTime;
    }

    public double getAverageResponseTime() {
        return averageResponseTime;
    }

    public double getCpuUtilization() {
        return cpuUtilization;
    }

    public double getThroughput() {
        return throughput;
    }

    public int getTotalSimulationTime() {
        return totalSimulationTime;
    }

    public int getTotalIdleTime() {
        return totalIdleTime;
    }

    public int getTotalBusyTime() {
        return totalBusyTime;
    }
}
