package lk.ijse.drras.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * PayHere Checkout hash and notification checksum.
 * Both are MD5 hex digests in uppercase. The merchant secret is hashed on its own first
 * and that digest is appended. The amount in the checkout hash is exactly two decimal places.
 * The notification checksum uses the amount and status code strings PayHere posted, unchanged
 * apart from surrounding whitespace.
 */
public final class PayHereSignatures {

    private PayHereSignatures() {
    }

    public static String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String checkoutHash(
            String merchantId,
            String orderId,
            String formattedAmount,
            String currency,
            String merchantSecret) {
        return upperMd5(merchantId + orderId + formattedAmount + currency + upperMd5(merchantSecret));
    }

    public static String notificationHash(
            String merchantId,
            String orderId,
            String payHereAmount,
            String payHereCurrency,
            String statusCode,
            String merchantSecret) {
        return upperMd5(merchantId
                + orderId
                + payHereAmount
                + payHereCurrency
                + statusCode
                + upperMd5(merchantSecret));
    }

    /**
     * Compares two strings without stopping at the first different character when their lengths match.
     */
    public static boolean matches(String expected, String presented) {
        if (expected == null || presented == null) {
            return false;
        }
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        byte[] presentedBytes = presented.toUpperCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expectedBytes, presentedBytes);
    }

    private static String upperMd5(String value) {
        try {
            byte[] hashed = MessageDigest.getInstance("MD5")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashed.length * 2);
            for (byte current : hashed) {
                hex.append(String.format("%02x", current));
            }
            return hex.toString().toUpperCase(Locale.ROOT);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("MD5 is not available", exception);
        }
    }
}
