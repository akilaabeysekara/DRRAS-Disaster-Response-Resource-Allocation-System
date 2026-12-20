package lk.ijse.drras.util;

import lk.ijse.drras.enums.donation.CardBrand;

import java.util.Locale;

/**
 * Keeps only a brand and the last four digits from a PayHere notification.
 * The posted card number is not returned and must not be stored.
 */
public final class PayHereCardDetails {

    private PayHereCardDetails() {
    }

    public static String last4(String cardNo) {
        if (cardNo == null || cardNo.isBlank()) {
            return null;
        }
        StringBuilder digits = new StringBuilder(cardNo.length());
        for (int index = 0; index < cardNo.length(); index++) {
            char character = cardNo.charAt(index);
            if (character >= '0' && character <= '9') {
                digits.append(character);
            }
        }
        if (digits.length() < 4) {
            return null;
        }
        return digits.substring(digits.length() - 4);
    }

    public static String brand(String method) {
        if (method == null || method.isBlank()) {
            return null;
        }
        String normalized = method.trim().toUpperCase(Locale.ROOT);
        String mapped = switch (normalized) {
            case "VISA" -> "VISA";
            case "MASTER", "MASTERCARD" -> "MASTERCARD";
            case "AMEX" -> "AMEX";
            case "UNIONPAY" -> "UNIONPAY";
            case "JCB" -> "JCB";
            default -> null;
        };
        if (mapped != null) {
            return mapped;
        }
        return CardBrand.parse(normalized).map(CardBrand::name).orElse(null);
    }
}
