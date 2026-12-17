package lk.ijse.drras.service.user;

public final class PasswordResetMessages {

    public static final String REQUEST_ACCEPTED =
            "If an account exists for that email, a password reset link has been sent.";
    public static final String EMAIL_NOT_REGISTERED = "This email is not registered";
    public static final String MAIL_UNAVAILABLE =
            "Password reset email is temporarily unavailable. Try again later.";
    public static final String RESET_COMPLETE = "Password reset successful";
    public static final String INVALID_TOKEN = "This reset link is invalid.";
    public static final String EXPIRED_TOKEN = "This reset link has expired.";
    public static final String USED_TOKEN = "This reset link has already been used.";

    private PasswordResetMessages() {
    }
}
