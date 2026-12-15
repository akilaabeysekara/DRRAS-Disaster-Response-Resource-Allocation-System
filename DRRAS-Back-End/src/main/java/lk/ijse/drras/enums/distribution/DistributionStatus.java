package lk.ijse.drras.enums.distribution;

public enum DistributionStatus {
    ALLOCATED,
    DISPATCHED,
    DELIVERED,
    CONFIRMED,
    CANCELLED;

    public boolean canTransitionTo(DistributionStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case ALLOCATED -> target == DISPATCHED || target == CANCELLED;
            case DISPATCHED -> target == DELIVERED || target == CANCELLED;
            case DELIVERED -> target == CONFIRMED || target == CANCELLED;
            case CONFIRMED, CANCELLED -> false;
        };
    }

    public boolean isOpen() {
        return this == ALLOCATED || this == DISPATCHED || this == DELIVERED;
    }
}
