package cpu;

import java.util.List;

/**
 * Standard interface for CPU scheduling algorithm implementations.
 * Enables decoupled simulation logic and plug-and-play UI integration.
 */
public interface CPUScheduler {

    /**
     * Executes the CPU scheduling algorithm on the provided list of processes.
     *
     * @param processes List of input processes with arrival time, burst time, and priority.
     * @return CPUScheduleResult containing execution timeline, per-process metrics, and summary stats.
     */
    CPUScheduleResult schedule(List<Process> processes);

    /**
     * Returns the user-friendly display name of the algorithm.
     */
    String getAlgorithmName();
}
