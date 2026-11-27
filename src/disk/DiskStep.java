package disk;

/**
 * Model representing a single head movement step in disk scheduling.
 *
 * Use:
 * - One step = the head moving from one cylinder to the next, with the distance travelled
 *   and a short description (e.g. "Serve request", "Return jump (no service)").
 *
 * Connections:
 * - Created by disk algorithms such as {@link CSCAN} while building the seek path.
 * - Collected in {@link DiskScheduleResult#getSteps()}.
 * - Each step becomes one row of the step table in ui.DiskSchedulingPanel
 *   (Step #, From, To, Head Movement, Action).
 *
 *
 *
 *
 * Student guide:
 * Stores the details of one disk head movement, like a single row in a travel log.
 * How the code works: 
 * The constructor records step number, start cylinder, end cylinder, distance, and description.
 * Getters expose each detail and toString() creates a debug summary. A zero-distance step can still
 * represent servicing a duplicate request.
 * File connections: 
 * CSCAN creates these objects when measuring adjacent positions in its path. DiskScheduleResult stores
 * the steps. DiskSchedulingPanel reads them into its movement table, including boundary travel and
 * return jumps.
 */
public class DiskStep {

    private final int stepNumber;
    private final int fromCylinder;
    private final int toCylinder;
    private final int seekDistance;
    private final String description;

    public DiskStep(int stepNumber, int fromCylinder, int toCylinder, int seekDistance, String description) {
        this.stepNumber = stepNumber;
        this.fromCylinder = fromCylinder;
        this.toCylinder = toCylinder;
        this.seekDistance = seekDistance;
        this.description = description;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public int getFromCylinder() {
        return fromCylinder;
    }

    public int getToCylinder() {
        return toCylinder;
    }

    public int getSeekDistance() {
        return seekDistance;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("Step %d: %d -> %d (Distance: %d) [%s]",
                stepNumber, fromCylinder, toCylinder, seekDistance, description);
    }
}
