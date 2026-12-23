package lk.ijse.drras.support;

import jakarta.mail.BodyPart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import lk.ijse.drras.service.mail.DrrasEmailLogo;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class MimeAttachments {

    private MimeAttachments() {
    }

    public static byte[] requirePdf(MimeMessage mime, String filename) throws Exception {
        mime.saveChanges();
        assertThat(mime.getContentType()).contains("multipart");
        List<BodyPart> attachments = new ArrayList<>();
        collectFileAttachments(mime.getContent(), attachments);
        assertThat(attachments).hasSize(1);
        BodyPart attachment = attachments.get(0);
        assertThat(attachment.getFileName()).isEqualTo(filename);
        assertThat(attachment.getDisposition()).isEqualToIgnoringCase(Part.ATTACHMENT);
        assertThat(attachment.getContentType()).contains("application/pdf");
        assertThat(header(attachment, "Content-Disposition")).contains("attachment").contains(filename);
        byte[] bytes;
        try (InputStream input = attachment.getInputStream()) {
            bytes = input.readAllBytes();
        }
        assertThat(bytes).isNotEmpty();
        assertThat(new String(bytes, 0, 5)).isEqualTo("%PDF-");
        return bytes;
    }

    public static byte[] requireInlineLogo(MimeMessage mime) throws Exception {
        mime.saveChanges();
        List<BodyPart> inline = new ArrayList<>();
        collectInlineParts(mime.getContent(), inline);
        assertThat(inline).hasSize(1);
        BodyPart logo = inline.get(0);
        String[] contentIds = logo.getHeader("Content-ID");
        assertThat(contentIds).isNotNull();
        assertThat(contentIds[0]).isEqualTo("<" + DrrasEmailLogo.CONTENT_ID + ">");
        assertThat(logo.getContentType()).startsWith("image/png");
        assertThat(logo.getContentType()).doesNotContain("name=");
        assertThat(logo.getDisposition()).isEqualToIgnoringCase(Part.INLINE);
        assertThat(header(logo, "Content-Disposition")).isEqualTo("inline");
        assertThat(header(logo, "Content-Disposition")).doesNotContain("filename");
        assertThat(logo.getFileName()).isNull();
        assertThat(header(logo, "Content-Transfer-Encoding")).isEqualTo("base64");
        byte[] bytes;
        try (InputStream input = logo.getInputStream()) {
            bytes = input.readAllBytes();
        }
        assertThat(bytes).isEqualTo(DrrasEmailLogo.bytes());
        return bytes;
    }

    public static String html(MimeMessage mime) throws Exception {
        mime.saveChanges();
        String html = findHtml(mime);
        assertThat(html).isNotBlank();
        return html;
    }

    public static String plainText(MimeMessage mime) throws Exception {
        mime.saveChanges();
        String text = findPlainText(mime);
        assertThat(text).isNotBlank();
        return text;
    }

    public static void requireInlineLogoMime(MimeMessage mime) throws Exception {
        mime.saveChanges();
        requireInlineLogo(mime);
        String html = html(mime);
        assertThat(html).contains("cid:" + DrrasEmailLogo.CONTENT_ID);
        assertThat(html).contains("align=\"right\"");
        assertThat(countInlineLogos(mime.getContent())).isEqualTo(1);
        List<BodyPart> attachments = new ArrayList<>();
        collectFileAttachments(mime.getContent(), attachments);
        assertThat(attachments)
                .noneMatch(part -> {
                    try {
                        return part.isMimeType("image/png")
                                || DrrasEmailLogo.CONTENT_ID.equals(stripCid(header(part, "Content-ID")));
                    } catch (Exception exception) {
                        throw new IllegalStateException(exception);
                    }
                });
        assertThat(mime.getContentType()).contains("multipart");
    }

    public static String pdfText(byte[] pdf) throws Exception {
        try (PDDocument document = Loader.loadPDF(pdf)) {
            return new PDFTextStripper().getText(document);
        }
    }

    public static boolean pdfHasImage(byte[] pdf) throws Exception {
        try (PDDocument document = Loader.loadPDF(pdf)) {
            PDResources resources = document.getPage(0).getResources();
            for (var name : resources.getXObjectNames()) {
                PDXObject object = resources.getXObject(name);
                if (object instanceof PDImageXObject) {
                    return true;
                }
            }
            return false;
        }
    }

    private static void collectFileAttachments(Object content, List<BodyPart> attachments) throws Exception {
        if (content instanceof MimeMultipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart part = multipart.getBodyPart(i);
                if (isInline(part)) {
                    continue;
                }
                if (part.getFileName() != null && !part.getFileName().isBlank()) {
                    attachments.add(part);
                } else {
                    collectFileAttachments(part.getContent(), attachments);
                }
            }
        }
    }

    private static void collectInlineParts(Object content, List<BodyPart> inline) throws Exception {
        if (content instanceof MimeMultipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart part = multipart.getBodyPart(i);
                if (isInline(part)) {
                    inline.add(part);
                } else {
                    collectInlineParts(part.getContent(), inline);
                }
            }
        }
    }

    private static String findPlainText(Part part) throws Exception {
        if (part.isMimeType("text/plain")) {
            Object content = part.getContent();
            return content == null ? null : content.toString();
        }
        Object content = part.getContent();
        if (content instanceof MimeMultipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                String text = findPlainText(multipart.getBodyPart(i));
                if (text != null) {
                    return text;
                }
            }
        }
        return null;
    }

    private static int countInlineLogos(Object content) throws Exception {
        int count = 0;
        if (content instanceof MimeMultipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart part = multipart.getBodyPart(i);
                if (isInline(part) && part.isMimeType("image/png")) {
                    count++;
                } else {
                    count += countInlineLogos(part.getContent());
                }
            }
        }
        return count;
    }

    private static String header(BodyPart part, String name) throws Exception {
        String[] values = part.getHeader(name);
        return values == null || values.length == 0 ? null : values[0];
    }

    private static String stripCid(String contentId) {
        if (contentId == null) {
            return null;
        }
        String trimmed = contentId.trim();
        if (trimmed.startsWith("<") && trimmed.endsWith(">") && trimmed.length() > 2) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static String findHtml(Part part) throws Exception {
        if (part.isMimeType("text/html")) {
            Object content = part.getContent();
            return content == null ? null : content.toString();
        }
        Object content = part.getContent();
        if (content instanceof String text && (part.isMimeType("text/html") || text.contains("<html"))) {
            return text;
        }
        if (content instanceof MimeMultipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                String html = findHtml(multipart.getBodyPart(i));
                if (html != null) {
                    return html;
                }
            }
        }
        return null;
    }

    private static boolean isInline(BodyPart part) throws Exception {
        if (Part.INLINE.equalsIgnoreCase(part.getDisposition())) {
            return true;
        }
        String[] contentIds = part.getHeader("Content-ID");
        return contentIds != null && contentIds.length > 0;
    }
}
