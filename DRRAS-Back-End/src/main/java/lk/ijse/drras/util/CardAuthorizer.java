package lk.ijse.drras.util;

import lk.ijse.drras.enums.donation.CardBrand;
import lk.ijse.drras.exception.CustomException;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Checks a card for a one-time donation charge.
 * The result is the brand and last four digits. The card number and security code are not returned.
 */
public final class CardAuthorizer {

    public record AuthorizedCard(String brand, String last4) {
    }

    private static final String DECLINED = "4000000000000002";

    private CardAuthorizer() {
    }

    public static AuthorizedCard authorize(String cardNumber, int expiryMonth, int expiryYear, String cvv, LocalDate today) {
        String digits = digitsOnly(cardNumber);
        if (digits.length() < 13 || digits.length() > 19 || !luhn(digits)) {
            throw new CustomException("Card number is not valid");
        }
        if (DECLINED.equals(digits)) {
            throw new CustomException("The card was declined");
        }
        if (expiryMonth < 1 || expiryMonth > 12) {
            throw new CustomException("Card expiry month is not valid");
        }
        YearMonth expiry = YearMonth.of(expiryYear, expiryMonth);
        if (expiry.isBefore(YearMonth.from(today))) {
            throw new CustomException("Card has expired");
        }
        CardBrand brand = CardBrand.identify(digits)
                .orElseThrow(() -> new CustomException("This card is not accepted"));
        if (!brand.acceptsLength(digits.length())) {
            throw new CustomException("Card number length does not match " + brand.displayName());
        }
        String code = cvv == null ? "" : cvv.trim();
        if (!code.chars().allMatch(Character::isDigit) || code.length() != brand.securityCodeLength()) {
            throw new CustomException("Security code is not valid");
        }
        return new AuthorizedCard(brand.name(), digits.substring(digits.length() - 4));
    }

    private static String digitsOnly(String cardNumber) {
        if (cardNumber == null) {
            return "";
        }
        StringBuilder digits = new StringBuilder(cardNumber.length());
        for (int index = 0; index < cardNumber.length(); index++) {
            char character = cardNumber.charAt(index);
            if (character >= '0' && character <= '9') {
                digits.append(character);
            } else if (character != ' ' && character != '-') {
                return "";
            }
        }
        return digits.toString();
    }

    private static boolean luhn(String digits) {
        int sum = 0;
        boolean alternate = false;
        for (int index = digits.length() - 1; index >= 0; index--) {
            int value = digits.charAt(index) - '0';
            if (alternate) {
                value *= 2;
                if (value > 9) {
                    value -= 9;
                }
            }
            sum += value;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }
}
