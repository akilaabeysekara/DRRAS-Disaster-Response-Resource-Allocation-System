package lk.ijse.drras.enums.donation;

import java.util.Arrays;
import java.util.Optional;

/**
 * Card networks a donor can pay with. Cash stays a separate ledger method.
 */
public enum CardBrand {

    VISA("Visa", 3),
    MASTERCARD("Mastercard", 3),
    AMEX("American Express", 4),
    UNIONPAY("UnionPay", 3),
    JCB("JCB", 3);

    private final String displayName;
    private final int securityCodeLength;

    CardBrand(String displayName, int securityCodeLength) {
        this.displayName = displayName;
        this.securityCodeLength = securityCodeLength;
    }

    public String displayName() {
        return displayName;
    }

    public int securityCodeLength() {
        return securityCodeLength;
    }

    public boolean acceptsLength(int length) {
        return switch (this) {
            case VISA -> length == 13 || length == 16 || length == 19;
            case MASTERCARD, JCB -> length == 16;
            case AMEX -> length == 15;
            case UNIONPAY -> length >= 16 && length <= 19;
        };
    }

    public static Optional<CardBrand> identify(String digits) {
        if (digits == null || digits.length() < 4) {
            return Optional.empty();
        }
        if (digits.startsWith("34") || digits.startsWith("37")) {
            return Optional.of(AMEX);
        }
        int prefix4 = Integer.parseInt(digits.substring(0, 4));
        if (prefix4 >= 3528 && prefix4 <= 3589) {
            return Optional.of(JCB);
        }
        if (prefix4 >= 2221 && prefix4 <= 2720) {
            return Optional.of(MASTERCARD);
        }
        int prefix2 = Integer.parseInt(digits.substring(0, 2));
        if (prefix2 >= 51 && prefix2 <= 55) {
            return Optional.of(MASTERCARD);
        }
        if (digits.startsWith("62")) {
            return Optional.of(UNIONPAY);
        }
        if (digits.startsWith("4")) {
            return Optional.of(VISA);
        }
        return Optional.empty();
    }

    public static Optional<CardBrand> parse(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(brand -> brand.name().equalsIgnoreCase(value.trim()))
                .findFirst();
    }
}
