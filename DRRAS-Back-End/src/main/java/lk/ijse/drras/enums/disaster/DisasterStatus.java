package lk.ijse.drras.enums.disaster;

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

    /** A victim can report against a confirmed event or one that is still awaiting confirmation. */
    public boolean acceptsRequests() {
        return isActive() || this == UNVERIFIED;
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
