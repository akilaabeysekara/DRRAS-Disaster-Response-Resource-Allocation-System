package lk.ijse.drras.service.mail;

/**
 * Sender settings for transactional mail. The SMTP password is not stored here.
 */
public record MailTransportSettings(String host, String from, String fromName) {

    public MailTransportSettings {
        host = MailTransport.normalize(host);
        from = MailTransport.normalize(from);
        fromName = MailTransport.normalize(fromName);
    }

    public boolean configured() {
        return !host.isEmpty() && !from.isEmpty();
    }
}
