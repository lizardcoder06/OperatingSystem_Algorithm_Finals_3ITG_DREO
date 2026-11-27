package disk;

import java.util.Collections;
import java.util.List;

/**
 * Data model encapsulating the complete output of a disk scheduling simulation.
 * Contains seek sequence, step-by-step movement details, and seek metrics.
 *
 * Use:
 * - Result "answer sheet" of one disk simulation: the order of cylinders the head visited
 *   (starting with the initial head), every movement step, total head movement and average seek distance.
 *
 * Connections:
 * - Returned by {@link DiskScheduler#schedule(int, java.util.List, int, DiskDirection)}
 *   (implemented by {@link CSCAN} and {@link SSTF}).
 * - Holds a list of {@link DiskStep} objects and the {@link DiskDirection} used.
 * - Read by ui.DiskSchedulingPanel: the seek sequence goes to ui.SeekPathGraphPanel, the steps go to
 *   the step table, and the totals go to the metric cards.
 *
 *
 *
 *
 * Student guide:
 * Packages a disk route and its movement statistics into one return value.
 * How the code works: 
 * The constructor stores initial head, disk size, direction, seek sequence, step list, total movement,
 * and average distance. Getters expose the values. Null lists become empty lists. final fields prevent
 * reassignment, but the stored lists remain shared and are returned directly, so this is not deeply
 * immutable.
 * File connections: 
 * Returned by CSCAN through the DiskScheduler contract. Contains DiskStep objects and DiskDirection.
 * DiskSchedulingPanel passes its sequence to SeekPathGraphPanel and uses its steps and totals for
 * table rows and summary labels.
 */
public class DiskScheduleResult {

    private final int initialHead;
    private final int diskSize;
    private final DiskDirection direction;
    private final List<Integer> seekSequence;
    private final List<DiskStep> steps;
    private final int totalHeadMovement;
    private final double averageSeekDistance;

    public DiskScheduleResult(int initialHead,
                              int diskSize,
                              DiskDirection direction,
                              List<Integer> seekSequence,
                              List<DiskStep> steps,
                              int totalHeadMovement,
                              double averageSeekDistance) {
        this.initialHead = initialHead;
        this.diskSize = diskSize;
        this.direction = direction;
        this.seekSequence = seekSequence != null ? seekSequence : Collections.emptyList();
        this.steps = steps != null ? steps : Collections.emptyList();
        this.totalHeadMovement = totalHeadMovement;
        this.averageSeekDistance = averageSeekDistance;
    }

    public int getInitialHead() {
        return initialHead;
    }

    public int getDiskSize() {
        return diskSize;
    }

    public DiskDirection getDirection() {
        return direction;
    }

    public List<Integer> getSeekSequence() {
        return seekSequence;
    }

    public List<DiskStep> getSteps() {
        return steps;
    }

    public int getTotalHeadMovement() {
        return totalHeadMovement;
    }

    public double getAverageSeekDistance() {
        return averageSeekDistance;
    }
}
