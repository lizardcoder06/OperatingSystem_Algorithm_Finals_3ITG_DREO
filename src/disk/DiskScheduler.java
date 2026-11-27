package disk;

import java.util.List;

/**
 * Standard interface for Disk scheduling algorithm implementations.
 * Enables decoupled simulation logic and plug-and-play UI integration.
 *
 *
 *
 * Student guide:
 * Defines the shared method signatures for disk scheduling algorithms.
 * How the code works: 
 * schedule() takes the starting head, requested cylinders, disk size, and direction, and promises a
 * DiskScheduleResult. getAlgorithmName() provides a display label. The interface itself does not
 * choose a route.
 * File connections: 
 * CSCAN and SSTF declare that they implement this interface, although SSTF is unfinished. Uses
 * DiskDirection and DiskScheduleResult. The current DiskSchedulingPanel constructs CSCAN directly
 * instead of storing a DiskScheduler variable.
 */
public interface DiskScheduler {

    /**
     * Executes the disk scheduling algorithm.
     *
     * @param initialHead Starting cylinder position of the disk head.
     * @param requests    List of requested cylinder track numbers.
     * @param diskSize    Total number of cylinders on disk (range 0 to diskSize - 1).
     * @param direction   Initial direction for directional algorithms (HIGH / LOW).
     * @return DiskScheduleResult containing seek sequence, step movements, and aggregate seek stats.
     */
    DiskScheduleResult schedule(int initialHead, List<Integer> requests, int diskSize, DiskDirection direction);

    /**
     * Returns the user-friendly display name of the algorithm.
     */
    String getAlgorithmName();
}
