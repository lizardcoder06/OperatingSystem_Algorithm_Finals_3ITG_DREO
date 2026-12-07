package disk;

/**
 * Enumeration representing the initial head movement direction for scan-based disk scheduling algorithms.
 *
 * HIGH moves toward larger cylinders; LOW moves toward zero.
 * fromString() defaults to HIGH when the input does not identify a LOW direction.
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
