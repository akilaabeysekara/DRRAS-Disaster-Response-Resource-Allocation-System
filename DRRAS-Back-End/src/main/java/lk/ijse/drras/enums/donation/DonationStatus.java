package lk.ijse.drras.enums.donation;

public enum DonationStatus {
    PENDING,
    VERIFIED,
    REJECTED;

    public boolean canTransitionTo(DonationStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> target == VERIFIED || target == REJECTED;
            case VERIFIED, REJECTED -> false;
        };
    }
}
