package lk.ijse.drras.security;

import lk.ijse.drras.exception.CustomException;

/**
 * Account passwords, including public registration. A password is 12 to 100 characters
 * and contains at least one letter and one digit.
 */
public final class PasswordPolicy {

    public static final int MINIMUM_LENGTH = 12;
    public static final int MAXIMUM_LENGTH = 100;
    public static final String MESSAGE =
            "Password must be 12 to 100 characters and include a letter and a digit";

    private PasswordPolicy() {
    }

    public static boolean accepts(String password) {
        if (password == null || password.length() < MINIMUM_LENGTH || password.length() > MAXIMUM_LENGTH) {
            return false;
        }
        boolean letter = false;
        boolean digit = false;
        for (int index = 0; index < password.length(); index++) {
            char character = password.charAt(index);
            if (Character.isLetter(character)) {
                letter = true;
            } else if (Character.isDigit(character)) {
                digit = true;
            }
        }
        return letter && digit;
    }

    public static void require(String password) {
        if (!accepts(password)) {
            throw new CustomException(MESSAGE);
        }
    }
}
