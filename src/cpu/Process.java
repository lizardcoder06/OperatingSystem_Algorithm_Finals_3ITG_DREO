package cpu;

/**
 * Model representing a CPU scheduling process unit with execution and timing metrics.
 *
 *
 *
 * Student guide:
 * Stores one simulated CPU job, including its input values and computed timing results.
 * How the code works: 
 * Constructors accept PID, arrival time, burst time, and optionally priority. The copy constructor
 * copies all fields, including tracking fields. Getters read values and setters update timing results.
 * A value of -1 for first execution or response means execution has not been recorded. getNumericPid()
 * extracts digits so P2 sorts before P10. toString() gives a readable debug summary.
 * File connections: 
 * CPUSchedulingPanel creates input Process objects. Both CPU algorithms work on copies and return
 * completed processes through CPUScheduleResult. This class models a job; it does not start a real
 * operating-system process. Priority is stored and displayed but is not a selection rule for the
 * implemented algorithms.
 */
public class Process {

    private final String pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;

    // Execution tracking and computed metrics
    private int remainingTime;
    private int completionTime;
    private int turnaroundTime;
    private int waitingTime;
    private int responseTime = -1;
    private int firstExecutionTime = -1;

    public Process(String pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingTime = burstTime;
    }

    public Process(String pid, int arrivalTime, int burstTime) {
        this(pid, arrivalTime, burstTime, 0);
    }

    /**
     * Copy constructor to create a fresh copy for simulation runs.
     */
    public Process(Process other) {
        this.pid = other.pid;
        this.arrivalTime = other.arrivalTime;
        this.burstTime = other.burstTime;
        this.priority = other.priority;
        this.remainingTime = other.remainingTime;
        this.completionTime = other.completionTime;
        this.turnaroundTime = other.turnaroundTime;
        this.waitingTime = other.waitingTime;
        this.responseTime = other.responseTime;
        this.firstExecutionTime = other.firstExecutionTime;
    }

    // Getters and Setters
    public String getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getPriority() {
        return priority;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }

    public int getCompletionTime() {
        return completionTime;
    }

    public void setCompletionTime(int completionTime) {
        this.completionTime = completionTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public void setTurnaroundTime(int turnaroundTime) {
        this.turnaroundTime = turnaroundTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public void setWaitingTime(int waitingTime) {
        this.waitingTime = waitingTime;
    }

    public int getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(int responseTime) {
        this.responseTime = responseTime;
    }

    public int getFirstExecutionTime() {
        return firstExecutionTime;
    }

    public void setFirstExecutionTime(int firstExecutionTime) {
        this.firstExecutionTime = firstExecutionTime;
    }

    /**
     * Helper to parse integer PID for tie-breaking comparison (e.g. "P1" -> 1).
     */
    public int getNumericPid() {
        try {
            return Integer.parseInt(pid.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    @Override
    public String toString() {
        return String.format("Process{pid='%s', arrival=%d, burst=%d, priority=%d, completion=%d, turnaround=%d, waiting=%d, response=%d}",
                pid, arrivalTime, burstTime, priority, completionTime, turnaroundTime, waitingTime, responseTime);
    }
}
