package cpu;

/**
 * Model representing an execution interval (burst or idle slice) on the CPU Gantt chart.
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

    public static CPUGanttBlock processBlock(String processId, int startTime, int endTime) {
        return new CPUGanttBlock(processId, startTime, endTime, false);
    }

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

    public int getDuration() {
        return endTime - startTime;
    }

    @Override
    public String toString() {
        return String.format("[%d - %d: %s]", startTime, endTime, isIdle ? "IDLE" : processId);
    }
}
