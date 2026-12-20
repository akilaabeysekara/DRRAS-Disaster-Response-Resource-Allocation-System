package lk.ijse.drras.util;

import lk.ijse.drras.enums.donation.PaymentStatus;

/**
 * Official PayHere notification status codes.
 */
public final class PayHereStatuses {

    private PayHereStatuses() {
    }

    public static PaymentStatus fromCode(String statusCode) {
        if (statusCode == null) {
            return null;
        }
        return switch (statusCode) {
            case "2" -> PaymentStatus.SUCCESS;
            case "0" -> PaymentStatus.PENDING;
            case "-1" -> PaymentStatus.CANCELLED;
            case "-2" -> PaymentStatus.FAILED;
            case "-3" -> PaymentStatus.CHARGEDBACK;
            default -> null;
        };
    }
}
