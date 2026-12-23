package lk.ijse.drras.service.document.pdf;

import lk.ijse.drras.exception.DocumentGenerationException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;

/**
 * Shared DRRAS branding for generated PDFs. Fonts and the official logo are
 * loaded from the backend classpath so the production JAR does not depend on
 * a development filesystem path.
 */
public final class DrrasDocumentStyle {

    public static final String BRAND = "DRRAS";
    public static final String BRAND_FULL = "Disaster Response & Resource Allocation System";
    public static final String LOGO_RESOURCE = "/images/drras-logo.png";
    public static final PDRectangle PAGE = PDRectangle.A4;
    public static final float MARGIN = 48f;
    public static final Color NAVY = new Color(0x10, 0x28, 0x47);
    public static final Color BLUE = new Color(0x1D, 0x4E, 0xD8);
    public static final Color SLATE = new Color(0x33, 0x41, 0x55);
    public static final Color MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color LINE = new Color(0xE2, 0xE8, 0xF0);
    public static final Color PANEL = new Color(0xF8, 0xFA, 0xFC);
    public static final Color WHITE = Color.WHITE;
    public static final Color CONFIRMED = new Color(0x04, 0x78, 0x57);

    private DrrasDocumentStyle() {
    }

    public static Fonts load(PDDocument document) throws IOException {
        return new Fonts(
                loadFont(document, "/fonts/NotoSans-Regular.ttf"),
                loadFont(document, "/fonts/NotoSans-Bold.ttf"));
    }

    public static PDImageXObject logo(PDDocument document) throws IOException {
        byte[] bytes = readResource(LOGO_RESOURCE);
        return PDImageXObject.createFromByteArray(document, bytes, "drras-logo");
    }

    public static boolean logoPresent() {
        try (InputStream stream = DrrasDocumentStyle.class.getResourceAsStream(LOGO_RESOURCE)) {
            return stream != null;
        } catch (IOException exception) {
            return false;
        }
    }

    private static PDFont loadFont(PDDocument document, String resource) throws IOException {
        try (InputStream stream = DrrasDocumentStyle.class.getResourceAsStream(resource)) {
            if (stream == null) {
                throw new DocumentGenerationException("A required receipt font is missing");
            }
            return PDType0Font.load(document, stream, true);
        }
    }

    private static byte[] readResource(String resource) throws IOException {
        try (InputStream stream = DrrasDocumentStyle.class.getResourceAsStream(resource)) {
            if (stream == null) {
                throw new DocumentGenerationException("The official DRRAS logo is missing");
            }
            return stream.readAllBytes();
        }
    }

    public record Fonts(PDFont regular, PDFont bold) {
    }
}
