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
        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <body style="margin:0;padding:0;background:#f1f5f9;font-family:Segoe UI,Roboto,Helvetica,Arial,sans-serif;color:#0f172a;">
                  <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#f1f5f9;padding:24px 12px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:560px;background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;overflow:hidden;">
                          <tr>
                            <td style="background:#102847;padding:20px 28px;">
                              <p style="margin:0;font-size:13px;letter-spacing:0.08em;text-transform:uppercase;color:#bfdbfe;">Disaster Response</p>
                              <h1 style="margin:6px 0 0;font-size:22px;line-height:1.3;color:#ffffff;">DRRAS</h1>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:28px;">
                              <h2 style="margin:0 0 12px;font-size:20px;">Reset your password</h2>
                              <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:#334155;">We received a request to reset the password for this email address. Choose a new password from the secure link below.</p>
                              <p style="margin:0 0 20px;">
                                <a href="%s" style="display:inline-block;background:#059669;color:#ffffff;text-decoration:none;font-weight:600;font-size:15px;padding:12px 18px;border-radius:8px;">Reset password</a>
                              </p>
                              <p style="margin:0 0 12px;font-size:13px;line-height:1.6;color:#475569;">Or copy this link into your browser:<br><a href="%s" style="color:#1d4ed8;word-break:break-all;">%s</a></p>
                              <p style="margin:0 0 12px;font-size:14px;line-height:1.6;color:#334155;">This link expires in %s and can be used only once.</p>
                              <p style="margin:0;font-size:14px;line-height:1.6;color:#334155;">If you did not request a password reset, you can ignore this email. Your password will stay the same.</p>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:0 28px 24px;font-size:12px;line-height:1.5;color:#64748b;">DRRAS — Disaster Response &amp; Resource Allocation System</td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(escape(resetUrl), escape(resetUrl), escape(resetUrl), escape(lifetime));
        return new EmailMessage(to, "Reset your DRRAS password", text, html);
    }

    private static String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
