package disk;

import java.util.List;

/**
 * Standard interface for Disk scheduling algorithm implementations.
 * Enables decoupled simulation logic and plug-and-play UI integration.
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
