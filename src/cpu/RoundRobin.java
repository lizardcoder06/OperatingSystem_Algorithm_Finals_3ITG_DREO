package cpu;

import java.util.List;

/**
 * ============================================================================
 * CPU SCHEDULING ALGORITHM: Round Robin (RR)
 * ============================================================================
 * 
 * Assigned Member: [Input Member Name / Role Here]
 * Course / Section: ICS26012 - 3ITG
 * Group: DREO
 * 
 * Algorithm Overview & Rules:
 * 1. Preemptive / Time-Sliced: Each process is assigned a fixed time slice (time quantum).
 * 2. Execution Flow:
 *    - Process executes for up to min(remainingBurstTime, timeQuantum).
 *    - If remainingBurstTime > 0 after quantum expires, the process is preempted and re-enqueued.
 * 3. RR Queue Insertion Rule (from project guidelines):
 *    - If a new process arrives at the EXACT same time unit that a running process is preempted
 *      (time quantum expired), the NEW ARRIVAL is enqueued FIRST, followed by the preempted process.
 * 4. Tie-Breaking Rule (from project guidelines):
 *    - When processes tie on arrival time, enqueue earlier arrival time, then lower numeric PID.
 * 5. Idle Handling:
 *    - If no process is ready at time t, record CPU idle interval until the next process arrives.
 * 6. Metrics & Formulas:
 *    - Turnaround Time = Completion Time - Arrival Time
 *    - Waiting Time = Turnaround Time - Burst Time
 *    - Response Time = First CPU Execution Time - Arrival Time
 *    - CPU Utilization (%) = (Total Busy Time / Total Simulation Time) * 100
 *    - Throughput = Total Completed Processes / Total Simulation Time
 */
public class RoundRobin implements CPUScheduler {

    private int timeQuantum;

    public RoundRobin() {
        this(2); // Default quantum
    }

    public RoundRobin(int timeQuantum) {
        this.timeQuantum = Math.max(1, timeQuantum);
    }

    public int getTimeQuantum() {
        return timeQuantum;
    }

    public void setTimeQuantum(int timeQuantum) {
        this.timeQuantum = Math.max(1, timeQuantum);
    }

    @Override
    public String getAlgorithmName() {
        return "Round Robin (RR) [Quantum=" + timeQuantum + "]";
    }

    @Override
    public CPUScheduleResult schedule(List<Process> processes) {
        return schedule(processes, this.timeQuantum);
    }

    /**
     * Overloaded schedule method accepting a specific time quantum.
     */
    public CPUScheduleResult schedule(List<Process> processes, int quantum) {
        // ====================================================================
        // TODO: PLACE MEMBER IMPLEMENTATION CODE HERE
        // ====================================================================
        //
        // Step-by-step implementation guide:
        // 1. Create defensive copies of input processes to track remaining burst times.
        // 2. Initialize simulation time t = 0 and an empty FIFO ready queue.
        // 3. Loop until all processes have finished:
        //    a. Check and enqueue newly arrived processes at current time t (sorted by arrival, then PID).
        //    b. If ready queue is empty:
        //       - If unfinished processes remain, fast-forward/advance time to next arrival and record idle block.
        //    c. Dequeue process from ready queue.
        //    d. Record firstExecutionTime / responseTime if this is the process's first time on CPU.
        //    e. Execute process for execTime = min(process.remainingTime, quantum).
        //    f. Advance time t += execTime, record CPUGanttBlock.processBlock(pid, start, start + execTime).
        //    g. Check for any newly arrived processes during (start, start + execTime] and enqueue them FIRST.
        //    h. If current process still has remainingTime > 0, enqueue it AFTER new arrivals.
        //    i. If process completed, set completionTime, turnaroundTime, waitingTime.
        // 4. Compute aggregate metrics (avg turnaround, avg waiting, avg response, CPU utilization, throughput).
        // 5. Return new CPUScheduleResult(...).
        //
        // ====================================================================

        return null; // Replace with actual CPUScheduleResult once implemented
    }
}
