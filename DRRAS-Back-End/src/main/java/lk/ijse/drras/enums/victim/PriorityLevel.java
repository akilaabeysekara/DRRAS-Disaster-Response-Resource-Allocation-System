package lk.ijse.drras.enums.victim;

public enum PriorityLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    /** Lower rank is handled first. Declaration order is not the sort order. */
    public int urgencyRank() {
        return switch (this) {
            case CRITICAL -> 0;
            case HIGH -> 1;
            case MEDIUM -> 2;
            case LOW -> 3;
        };
    }
}
