package lk.ijse.drras.enums.victim;

public enum RequestStatus {
    PENDING,
    ASSIGNED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    /**
     * Allowed moves are forward along the response workflow, or cancellation
     * before the request is closed. Closed requests stay closed.
     */
    public boolean canTransitionTo(RequestStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> target == ASSIGNED || target == CANCELLED;
            case ASSIGNED -> target == IN_PROGRESS || target == CANCELLED;
            case IN_PROGRESS -> target == COMPLETED || target == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    public boolean isOpen() {
        return this == PENDING || this == ASSIGNED || this == IN_PROGRESS;
    }
}