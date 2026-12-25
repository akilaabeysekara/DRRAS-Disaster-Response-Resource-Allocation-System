package lk.ijse.drras.service.mail;

/**
 * Shared HTML shell for DRRAS transactional mail. Callers supply the body markup
 * and escape any value that came from outside the template.
 */
public final class TransactionalEmailHtml {

    private TransactionalEmailHtml() {
    }

    public static String document(String preheader, String heading, String bodyHtml) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <meta name="color-scheme" content="light">
                  <title>%s</title>
                </head>
                <body style="margin:0;padding:0;background:#f1f5f9;font-family:Segoe UI,Roboto,Helvetica,Arial,sans-serif;color:#0f172a;">
                  <div style="display:none;max-height:0;overflow:hidden;opacity:0;mso-hide:all;">%s</div>
                  <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#f1f5f9;padding:24px 12px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:560px;background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;overflow:hidden;">
                          %s
                          <tr>
                            <td style="padding:28px;">
                              <h2 style="margin:0 0 12px;font-size:20px;line-height:1.3;">%s</h2>
                              %s
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:0 28px 24px;font-size:12px;line-height:1.5;color:#64748b;">DRRAS - Disaster Response &amp; Resource Allocation System</td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(
                escape(heading),
                escape(preheader),
                header(),
                escape(heading),
                bodyHtml == null ? "" : bodyHtml);
    }

    static String header() {
        return """
                <tr>
                  <td style="background:#102847;padding:0;">
                    <table role="presentation" width="100%%" cellspacing="0" cellpadding="0">
                      <tr>
                        <td valign="middle" align="left" style="padding:18px 12px 18px 28px;">
                          <p style="margin:0;font-size:22px;line-height:1.3;color:#ffffff;font-weight:700;">DRRAS</p>
                          <p style="margin:6px 0 0;font-size:12px;line-height:1.4;letter-spacing:0.04em;color:#bfdbfe;">Disaster Response &amp; Resource Allocation System</p>
                        </td>
                        <td valign="middle" align="right" width="84" style="padding:16px 28px 16px 8px;">
                          <img src="%s" alt="DRRAS logo" width="56" height="56" style="display:block;border:0;outline:none;text-decoration:none;width:56px;height:56px;">
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
                <tr>
                  <td style="background:#1d4ed8;height:6px;line-height:6px;font-size:0;">&nbsp;</td>
                </tr>
                """.formatted(DrrasEmailLogo.PUBLIC_SRC);
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
