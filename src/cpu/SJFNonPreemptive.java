package cpu;

import java.util.List;

/**
 * ============================================================================
 * CPU SCHEDULING ALGORITHM: Shortest Job First (SJF - Non-Preemptive)
 * ============================================================================
 * 
 * Assigned Member: [Input Member Name / Role Here]
 * Course / Section: ICS26012 - 3ITG
 * Group: DREO
 * 
 * Algorithm Overview & Rules:
 * 1. Non-Preemptive: Once a process starts executing on the CPU, it runs until
 *    it completes its entire CPU burst.
 * 2. Selection Criteria: When the CPU becomes idle, select the process from the
 *    ready queue with the shortest burst time.
 * 3. Tie-Breaking Rule (from project guidelines):
 *    - If multiple processes have the same shortest burst time:
 *      a. Choose the process with the earlier arrival time.
 *      b. If arrival times are also identical, choose the process with the lower numeric PID.
 * 4. Idle Handling:
 *    - If no process has arrived at time t, record CPU idle interval until the next process arrives.
 * 5. Metrics & Formulas:
 *    - Turnaround Time = Completion Time - Arrival Time
 *    - Waiting Time = Turnaround Time - Burst Time
 *    - Response Time = First CPU Execution Time - Arrival Time
 *    - CPU Utilization (%) = (Total Busy Time / Total Simulation Time) * 100
 *    - Throughput = Total Completed Processes / Total Simulation Time
 */
public class SJFNonPreemptive implements CPUScheduler {

    @Override
    public String getAlgorithmName() {
        return "Shortest Job First (SJF Non-preemptive)";
    }

    @Override
    public CPUScheduleResult schedule(List<Process> processes) {
        // ====================================================================
        // TODO: PLACE MEMBER IMPLEMENTATION CODE HERE
        // ====================================================================
        //
        // Step-by-step implementation guide:
        // 1. Create defensive copies of input processes to avoid mutating input list.
        // 2. Track current simulation time starting at t = 0.
        // 3. Maintain a ready queue of arrived processes.
        // 4. Select process with minimum burstTime (apply tie-breaking: arrivalTime, then PID).
        // 5. If ready queue is empty and processes remain, advance time and record CPUGanttBlock.idleBlock().
        // 6. Execute selected process to completion, recording CPUGanttBlock.processBlock() and metrics.
        // 7. Calculate aggregate metrics (avg turnaround, avg waiting, avg response, CPU utilization, throughput).
        // 8. Return new CPUScheduleResult(...).
        //
        // ====================================================================

        return null; // Replace with actual CPUScheduleResult once implemented
    }
}
