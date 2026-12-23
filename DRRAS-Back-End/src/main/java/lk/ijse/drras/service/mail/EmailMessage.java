package lk.ijse.drras.service.mail;

import java.util.List;

/**
 * A transactional message. {@code html} is optional; plain text is always present.
 * Attachments are optional and stay in memory.
 */
public record EmailMessage(String to, String subject, String text, String html, List<EmailAttachment> attachments) {

    public EmailMessage {
        attachments = attachments == null || attachments.isEmpty() ? List.of() : List.copyOf(attachments);
    }

    public EmailMessage(String to, String subject, String text, String html) {
        this(to, subject, text, html, List.of());
    }

    public static EmailMessage text(String to, String subject, String text) {
        return new EmailMessage(to, subject, text, null);
    }

    public EmailMessage withAttachment(EmailAttachment attachment) {
        if (attachment == null) {
            return this;
        }
        return new EmailMessage(to, subject, text, html, List.of(attachment));
    }
}
