package cpu;

import java.util.List;

/**
 * Standard interface for CPU scheduling algorithm implementations.
 * Enables decoupled simulation logic and plug-and-play UI integration.
 */
public interface CPUScheduler {


    CPUScheduleResult schedule(List<Process> processes);

    String getAlgorithmName();
}
