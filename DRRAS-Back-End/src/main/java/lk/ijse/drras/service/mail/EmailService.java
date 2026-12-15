package lk.ijse.drras.service.mail;

/**
 * Sends transactional mail through the configured SMTP transport.
 * Callers keep their own message text. This service does not know about accounts or donations.
 */
public interface EmailService {

    boolean isConfigured();

    /**
     * @return true when the transport accepted the message
     */
    boolean send(EmailMessage message);
}
