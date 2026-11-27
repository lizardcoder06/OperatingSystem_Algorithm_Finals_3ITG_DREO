package cpu;

import java.util.List;

/**
 * Standard interface for CPU scheduling algorithm implementations.
 * Enables decoupled simulation logic and plug-and-play UI integration.
 *
 *
 *
 * Student guide:
 * Defines the common operations that a CPU scheduling algorithm promises to provide.
 * How the code works: 
 * An interface describes method signatures rather than the algorithm steps. schedule() accepts a List
 * of Process objects and returns a CPUScheduleResult. getAlgorithmName() supplies a readable algorithm
 * label.
 * File connections: 
 * Implemented by SJFNonPreemptive and RoundRobin. CPUSchedulingPanel can store either implementation
 * in a CPUScheduler variable and call the same schedule() method.
 */
public interface CPUScheduler {


    CPUScheduleResult schedule(List<Process> processes);

    String getAlgorithmName();
}
