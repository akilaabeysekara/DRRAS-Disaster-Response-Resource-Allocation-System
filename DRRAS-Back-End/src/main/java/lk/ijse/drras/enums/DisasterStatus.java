package lk.ijse.drras.enums;

public enum DisasterStatus {
    UNVERIFIED,
    ACTIVE,
    CONTAINED,
    RESOLVED,
    DISMISSED;

    /** Operational events still accept new victim requests. */
    public boolean isActive() {
        return this == ACTIVE || this == CONTAINED;
    }

    public boolean canTransitionTo(DisasterStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case UNVERIFIED -> target == ACTIVE || target == DISMISSED;
            case ACTIVE -> target == CONTAINED || target == RESOLVED;
            case CONTAINED -> target == ACTIVE || target == RESOLVED;
            case RESOLVED -> target == ACTIVE;
            case DISMISSED -> false;
        };
    }
}
