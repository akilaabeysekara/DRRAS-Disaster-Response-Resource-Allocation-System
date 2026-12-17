package lk.ijse.drras.service.mail;

/**
 * Resolves the SMTP host. An explicit host always wins. Brevo's relay is used only when
 * {@code BREVO_SMTP_USERNAME} and {@code BREVO_SMTP_KEY} are both set and no host was configured.
 */
public final class MailTransport {

    public static final String BREVO_SMTP_HOST = "smtp-relay.brevo.com";

    private MailTransport() {
    }

    public static String resolveHost(String mailHost, String springMailHost, String brevoUsername, String brevoKey) {
        String explicit = firstNonBlank(mailHost, springMailHost);
        if (!explicit.isEmpty()) {
            return explicit;
        }
        if (!normalize(brevoUsername).isEmpty() && !normalize(brevoKey).isEmpty()) {
            return BREVO_SMTP_HOST;
        }
        return "";
    }

    public static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String firstNonBlank(String first, String second) {
        String primary = normalize(first);
        if (!primary.isEmpty()) {
            return primary;
        }
        return normalize(second);
    }
}
