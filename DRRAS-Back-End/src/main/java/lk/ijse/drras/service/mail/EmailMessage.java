package lk.ijse.drras.service.mail;

/**
 * A transactional message. {@code html} is optional; plain text is always present.
 */
public record EmailMessage(String to, String subject, String text, String html) {

    public static EmailMessage text(String to, String subject, String text) {
        return new EmailMessage(to, subject, text, null);
    }
}
