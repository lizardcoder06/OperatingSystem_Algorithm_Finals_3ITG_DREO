package cpu;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

/**
 * ============================================================================
 * CPU SCHEDULING ALGORITHM: Round Robin (RR)
 * ============================================================================
 * 
 * Assigned Member: Haiden Elzeq A. Espe / Developer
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
 *
 *
 *
 * Student guide:
 * Simulates fair turns on the CPU using a fixed maximum time slice called the quantum.
 * How the code works: 
 * Constructors and setTimeQuantum() keep the quantum at least 1; the default is 2. schedule(processes)
 * delegates to the overload accepting a quantum. The simulation creates fresh Process objects from
 * input values only, orders arrivals, and uses a first-in-first-out queue. Each turn runs for
 * min(remaining time, quantum). New arrivals are queued before the unfinished running job is added
 * back. First response is recorded once; completion metrics are calculated when remaining time reaches
 * zero.
 * File connections: 
 * CPUSchedulingPanel supplies processes and quantum. Implements CPUScheduler and returns
 * CPUScheduleResult with execution slices. RoundRobinAndCSCANTest checks queue order, idle time, and
 * repeated runs.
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
        if (processes == null || processes.isEmpty()) {
            return new CPUScheduleResult(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    0.0, 0.0, 0.0, 0.0, 0.0,
                    0, 0, 0
            );
        }

        int effectiveQuantum = Math.max(1, quantum);

        // 1. Create defensive copies and sort by arrivalTime, then numeric PID (tie-breaking rule)
        List<Process> simProcesses = new ArrayList<>();
        for (Process p : processes) {
            // Copy inputs, not completion state, so a second run starts from scratch.
            simProcesses.add(new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority()));
        }
        simProcesses.sort(Comparator
                .comparingInt(Process::getArrivalTime)
                .thenComparingInt(Process::getNumericPid));

        int n = simProcesses.size();
        int currentTime = 0;
        int completedCount = 0;
        int nextArrivalIdx = 0;
        int totalIdleTime = 0;
        int totalBusyTime = 0;

        Queue<Process> readyQueue = new ArrayDeque<>();
        List<CPUGanttBlock> timeline = new ArrayList<>();

        // Enqueue initial processes arriving at t = 0
        while (nextArrivalIdx < n && simProcesses.get(nextArrivalIdx).getArrivalTime() <= currentTime) {
            readyQueue.add(simProcesses.get(nextArrivalIdx));
            nextArrivalIdx++;
        }

        // 3. Loop until all processes have finished
        while (completedCount < n) {
            // b. If ready queue is empty, fast-forward to next arrival and record idle block
            if (readyQueue.isEmpty()) {
                int nextArrivalTime = simProcesses.get(nextArrivalIdx).getArrivalTime();
                if (currentTime < nextArrivalTime) {
                    timeline.add(CPUGanttBlock.idleBlock(currentTime, nextArrivalTime));
                    totalIdleTime += (nextArrivalTime - currentTime);
                    currentTime = nextArrivalTime;
                }
                while (nextArrivalIdx < n && simProcesses.get(nextArrivalIdx).getArrivalTime() <= currentTime) {
                    readyQueue.add(simProcesses.get(nextArrivalIdx));
                    nextArrivalIdx++;
                }
            }

            // c. Dequeue process from ready queue
            Process current = readyQueue.poll();

            // d. Record firstExecutionTime / responseTime if first time on CPU
            if (current.getFirstExecutionTime() == -1) {
                current.setFirstExecutionTime(currentTime);
                current.setResponseTime(currentTime - current.getArrivalTime());
            }

            // e. Execute process for execTime = min(remainingTime, quantum)
            int startTime = currentTime;
            int execTime = Math.min(current.getRemainingTime(), effectiveQuantum);
            currentTime += execTime;
            totalBusyTime += execTime;
            current.setRemainingTime(current.getRemainingTime() - execTime);

            // f. Record Gantt block
            timeline.add(CPUGanttBlock.processBlock(current.getPid(), startTime, currentTime));

            // g. Enqueue any newly arrived processes during (startTime, currentTime] FIRST
            while (nextArrivalIdx < n && simProcesses.get(nextArrivalIdx).getArrivalTime() <= currentTime) {
                readyQueue.add(simProcesses.get(nextArrivalIdx));
                nextArrivalIdx++;
            }

            // h & i. Re-enqueue if remainingTime > 0, otherwise finalize metrics
            if (current.getRemainingTime() > 0) {
                readyQueue.add(current);
            } else {
                current.setCompletionTime(currentTime);
                current.setTurnaroundTime(current.getCompletionTime() - current.getArrivalTime());
                current.setWaitingTime(current.getTurnaroundTime() - current.getBurstTime());
                completedCount++;
            }
        }

        // Sort completed processes back by numeric PID for clean table display
        simProcesses.sort(Comparator.comparingInt(Process::getNumericPid));

        // 4. Compute aggregate metrics
        double sumTAT = 0;
        double sumWT = 0;
        double sumRT = 0;
        for (Process p : simProcesses) {
            sumTAT += p.getTurnaroundTime();
            sumWT += p.getWaitingTime();
            sumRT += p.getResponseTime();
        }

        double avgTurnaroundTime = sumTAT / n;
        double avgWaitingTime = sumWT / n;
        double avgResponseTime = sumRT / n;
        int totalSimulationTime = currentTime;
        double cpuUtilization = totalSimulationTime > 0
                ? ((double) totalBusyTime / totalSimulationTime) * 100.0
                : 0.0;
        double throughput = totalSimulationTime > 0
                ? (double) n / totalSimulationTime
                : 0.0;

        // 5. Return CPUScheduleResult
        return new CPUScheduleResult(
                timeline,
                simProcesses,
                avgTurnaroundTime,
                avgWaitingTime,
                avgResponseTime,
                cpuUtilization,
                throughput,
                totalSimulationTime,
                totalIdleTime,
                totalBusyTime
        );
    }
}
