package lk.ijse.drras.enums.shelter;

public enum ShelterStatus {
    OPEN,
    SUSPENDED,
    CLOSED;

    public boolean canTransitionTo(ShelterStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case OPEN -> target == SUSPENDED || target == CLOSED;
            case SUSPENDED -> target == OPEN || target == CLOSED;
            case CLOSED -> target == OPEN;
        };
    }

    public boolean acceptsCheckIn() {
        return this == OPEN;
    }
}
