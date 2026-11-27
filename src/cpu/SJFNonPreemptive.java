package cpu;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;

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
 *
 *
 *
 * Student guide:
 * Implements non-preemptive Shortest Job First scheduling.
 * How the code works: 
 * Copies fresh inputs, sorts arrivals, and uses a PriorityQueue ordered by burst, arrival, numeric
 * PID, then PID text. Only arrived jobs compete. An empty queue records idle time and jumps to the
 * next arrival. Each chosen process runs its full burst. Calculates completion, turnaround, waiting,
 * response, averages, utilization, and throughput. Empty inputs produce zero metrics.
 * File connections: 
 * Implements CPUScheduler. CPUSchedulingPanel calls it and displays CPUScheduleResult, Process rows,
 * and CPUGanttBlock intervals. AlgorithmVerificationTest checks its behavior.
 */
public class SJFNonPreemptive implements CPUScheduler {

    @Override
    public String getAlgorithmName() {
        return "Shortest Job First (SJF Non-preemptive)";
    }

    @Override
    public CPUScheduleResult schedule(List<Process> processes) {
        // Copy input values only: running again must start with fresh execution state.
        List<Process> arrivals = new ArrayList<>();
        long upperTime = 0;
        int latestArrival = 0;
        if (processes != null) {
            for (Process p : processes) {
                if (p == null) continue;
                if (p.getPid() == null || p.getArrivalTime() < 0 || p.getBurstTime() <= 0) {
                    throw new IllegalArgumentException("Processes need a PID, arrival >= 0 and burst > 0.");
                }
                arrivals.add(new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority()));
                upperTime += p.getBurstTime();
                latestArrival = Math.max(latestArrival, p.getArrivalTime());
            }
        }
        if (upperTime + latestArrival > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Simulation time exceeds the supported integer range.");
        }
        arrivals.sort(Comparator.comparingInt(Process::getArrivalTime));
        // Only arrived jobs enter this queue. The comparator decides who runs next.
        //READY QUEUE
        PriorityQueue<Process> ready = new PriorityQueue<>(Comparator
                .comparingInt(Process::getBurstTime)
                .thenComparingInt(Process::getArrivalTime)
                .thenComparingInt(Process::getNumericPid)
                .thenComparing(Process::getPid));
        List<CPUGanttBlock> timeline = new ArrayList<>();
        List<Process> completed = new ArrayList<>();
        int time = 0, next = 0, busy = 0, idle = 0;
        double turnaround = 0, waiting = 0, response = 0;


        while (completed.size() < arrivals.size()) {
            while (next < arrivals.size() && arrivals.get(next).getArrivalTime() <= time) {
                ready.add(arrivals.get(next++));
            }
            //IDLE TIME
            if (ready.isEmpty()) {
                // Skip the empty time gap instead of simulating every idle time unit.
                int nextTime = arrivals.get(next).getArrivalTime();
                timeline.add(CPUGanttBlock.idleBlock(time, nextTime));
                idle += nextTime - time;
                time = nextTime;
                continue;
            }
            Process current = ready.poll();
            int start = time;
            // Non-preemptive: run the entire burst even if a shorter job arrives meanwhile.
            time += current.getBurstTime();
            busy += current.getBurstTime();
            current.setFirstExecutionTime(start);
            current.setResponseTime(start - current.getArrivalTime());
            current.setCompletionTime(time);
            current.setTurnaroundTime(time - current.getArrivalTime());
            current.setWaitingTime(current.getTurnaroundTime() - current.getBurstTime());
            current.setRemainingTime(0);
            timeline.add(CPUGanttBlock.processBlock(current.getPid(), start, time));
            completed.add(current);
            turnaround += current.getTurnaroundTime();
            waiting += current.getWaitingTime();
            response += current.getResponseTime();
        }
        // Floating-point division keeps fractions; empty inputs produce zero metrics.
        int count = completed.size();
        return new CPUScheduleResult(timeline, completed,
                count == 0 ? 0 : turnaround / count,
                count == 0 ? 0 : waiting / count,
                count == 0 ? 0 : response / count,
                time == 0 ? 0 : 100.0 * busy / time,
                time == 0 ? 0 : (double) count / time, time, idle, busy);
    }
}
