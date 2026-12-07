package cpu;

import java.util.Collections;
import java.util.List;

/**
 * Data model encapsulating the complete output of a CPU scheduling simulation.
 * Contains execution timeline blocks, per-process metrics, and aggregate performance values.
 *
 * Null lists become empty lists; non-null lists are stored and returned directly.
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
