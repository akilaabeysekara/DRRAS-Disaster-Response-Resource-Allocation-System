package lk.ijse.drras.enums.rescue;

public enum RescueStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    FAILED;

    public boolean canTransitionTo(RescueStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> target == IN_PROGRESS || target == FAILED;
            case IN_PROGRESS -> target == COMPLETED || target == FAILED;
            case COMPLETED, FAILED -> false;
        };
    }

    public boolean isActive() {
        return this == PENDING || this == IN_PROGRESS;
    }
}
