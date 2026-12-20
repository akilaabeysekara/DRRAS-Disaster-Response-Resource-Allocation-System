package lk.ijse.drras.enums.donation;

/**
 * Ledger and PayHere states for one payment row.
 * Manual cash and manual card entries stay {@link #RECORDED} until an officer verifies the donation.
 * A PayHere checkout starts at {@link #PENDING} and changes only after a verified notification.
 */
public enum PaymentStatus {
    RECORDED,
    PENDING,
    SUCCESS,
    CANCELLED,
    FAILED,
    CHARGEDBACK;

    /**
     * Funds an officer may treat as received when verifying a monetary donation.
     * A pending, failed, cancelled, or charged-back card checkout does not qualify.
     */
    public boolean countsAsReceivedFunds() {
        return this == RECORDED || this == SUCCESS;
    }

    /**
     * PayHere may repeat a status. A captured payment can only move to a chargeback.
     * Failed, cancelled, charged-back, and manual rows do not change again.
     */
    public boolean canMoveTo(PaymentStatus target) {
        if (target == null || target == this) {
            return false;
        }
        return switch (this) {
            case PENDING -> target == SUCCESS || target == CANCELLED || target == FAILED || target == CHARGEDBACK;
            case SUCCESS -> target == CHARGEDBACK;
            case RECORDED, CANCELLED, FAILED, CHARGEDBACK -> false;
        };
    }
}
