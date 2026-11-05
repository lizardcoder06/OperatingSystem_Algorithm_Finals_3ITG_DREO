package disk;

/**
 * Model representing a single head movement step in disk scheduling.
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
