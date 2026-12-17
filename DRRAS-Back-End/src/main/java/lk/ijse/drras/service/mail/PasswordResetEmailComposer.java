package lk.ijse.drras.service.mail;

/**
 * Password-reset copy. The reset URL is the only place the raw token appears.
 */
public final class PasswordResetEmailComposer {

    private PasswordResetEmailComposer() {
    }

    public static EmailMessage compose(String to, String resetUrl, String lifetime) {
        String text = """
                DRRAS — Disaster Response & Resource Allocation System

                We received a request to reset the password for this email address.

                Open this link to choose a new password:
                %s

                The link expires in %s and can be used only once.

                If you did not request a password reset, you can ignore this email. Your password will stay the same.

                DRRAS
                """.formatted(resetUrl, lifetime);
        String safeUrl = TransactionalEmailHtml.escape(resetUrl);
        String safeLifetime = TransactionalEmailHtml.escape(lifetime);
        String body = """
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:#334155;">We received a request to reset the password for this email address. Choose a new password from the secure link below.</p>
                <p style="margin:0 0 20px;">
                  <a href="%s" style="display:inline-block;background:#059669;color:#ffffff;text-decoration:none;font-weight:600;font-size:15px;padding:12px 18px;border-radius:8px;">Reset password</a>
                </p>
                <p style="margin:0 0 12px;font-size:13px;line-height:1.6;color:#475569;">Or copy this link into your browser:<br><a href="%s" style="color:#1d4ed8;word-break:break-all;">%s</a></p>
                <p style="margin:0 0 12px;font-size:14px;line-height:1.6;color:#334155;">This link expires in %s and can be used only once.</p>
                <p style="margin:0;font-size:14px;line-height:1.6;color:#334155;">If you did not request a password reset, you can ignore this email. Your password will stay the same.</p>
                """.formatted(safeUrl, safeUrl, safeUrl, safeLifetime);
        String html = TransactionalEmailHtml.document(
                "This link expires in " + lifetime + " and can be used only once.",
                "Reset your password",
                body);
        return new EmailMessage(to, "Reset your DRRAS password", text, html);
    }
}
