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
                          <tr>
                            <td style="background:#102847;padding:20px 28px;">
                              <p style="margin:0;font-size:13px;letter-spacing:0.08em;text-transform:uppercase;color:#bfdbfe;">Disaster Response</p>
                              <h1 style="margin:6px 0 0;font-size:22px;line-height:1.3;color:#ffffff;">DRRAS</h1>
                            </td>
                          </tr>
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
                """.formatted(escape(heading), escape(preheader), escape(heading), bodyHtml == null ? "" : bodyHtml);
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
