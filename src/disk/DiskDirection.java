package disk;

/**
 * Enumeration representing the initial head movement direction for scan-based disk scheduling algorithms.
 *
 *
 *
 * Student guide:
 * Represents the two allowed initial directions using named enum values.
 * How the code works: 
 * HIGH means moving toward larger cylinder numbers; LOW means moving toward zero. Each value stores a
 * readable label returned by getDisplayName(). fromString() recognizes low/descending/down/0 text and
 * otherwise defaults to HIGH, including for null input.
 * File connections: 
 * DiskSchedulingPanel currently chooses an enum value by combo-box index. CSCAN uses it to partition
 * and sort requests. DiskScheduleResult records it. The planned SSTF algorithm does not need direction
 * to choose the nearest request.
 */
public enum DiskDirection {
    HIGH("High (Ascending / Towards Larger Cylinders)"),
    LOW("Low (Descending / Towards Cylinder 0)");

    private final String displayName;

    DiskDirection(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DiskDirection fromString(String text) {
        if (text == null) return HIGH;
        String lower = text.toLowerCase();
        if (lower.contains("low") || lower.contains("desc") || lower.contains("down") || lower.contains("0")) {
            return LOW;
        }
        return HIGH;
    }
}
