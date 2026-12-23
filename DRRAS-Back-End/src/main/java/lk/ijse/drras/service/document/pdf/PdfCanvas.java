package lk.ijse.drras.service.document.pdf;

import lk.ijse.drras.exception.DocumentGenerationException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Small PDFBox helper for in-memory A4 documents. Templates draw through this class
 * and never write a file.
 */
public final class PdfCanvas implements AutoCloseable {

    private final PDDocument document;
    private final DrrasDocumentStyle.Fonts fonts;
    private PDPage page;
    private PDPageContentStream stream;

    private PdfCanvas(PDDocument document, DrrasDocumentStyle.Fonts fonts) {
        this.document = document;
        this.fonts = fonts;
    }

    public static PdfCanvas open() {
        try {
            PDDocument document = new PDDocument();
            DrrasDocumentStyle.Fonts fonts = DrrasDocumentStyle.load(document);
            PdfCanvas canvas = new PdfCanvas(document, fonts);
            canvas.newPage();
            return canvas;
        } catch (IOException exception) {
            throw new DocumentGenerationException("The PDF document could not be created", exception);
        }
    }

    public PDImageXObject logo() {
        try {
            return DrrasDocumentStyle.logo(document);
        } catch (IOException exception) {
            throw new DocumentGenerationException("The official DRRAS logo could not be loaded", exception);
        }
    }

    public void image(PDImageXObject image, float x, float y, float width, float height) {
        try {
            stream.drawImage(image, x, y, width, height);
        } catch (IOException exception) {
            throw new DocumentGenerationException("The PDF document could not be drawn", exception);
        }
    }

    public DrrasDocumentStyle.Fonts fonts() {
        return fonts;
    }

    public float pageWidth() {
        return DrrasDocumentStyle.PAGE.getWidth();
    }

    public float pageHeight() {
        return DrrasDocumentStyle.PAGE.getHeight();
    }

    public void metadata(String title, String subject, String receiptNumber) {
        PDDocumentInformation information = document.getDocumentInformation();
        information.setTitle(title);
        information.setAuthor(DrrasDocumentStyle.BRAND);
        information.setSubject(subject);
        information.setCreator(DrrasDocumentStyle.BRAND + " Document Generation");
        information.setKeywords(receiptNumber);
        information.setCreationDate(Calendar.getInstance());
    }

    public void fill(Color color, float x, float y, float width, float height) {
        try {
            stream.setNonStrokingColor(color);
            stream.addRect(x, y, width, height);
            stream.fill();
        } catch (IOException exception) {
            throw new DocumentGenerationException("The PDF document could not be drawn", exception);
        }
    }

    public void line(Color color, float x1, float y1, float x2, float y2) {
        try {
            stream.setStrokingColor(color);
            stream.setLineWidth(0.8f);
            stream.moveTo(x1, y1);
            stream.lineTo(x2, y2);
            stream.stroke();
        } catch (IOException exception) {
            throw new DocumentGenerationException("The PDF document could not be drawn", exception);
        }
    }

    public void text(PDFont font, float size, Color color, float x, float y, String value) {
        String text = visible(font, value);
        if (text.isEmpty()) {
            return;
        }
        try {
            stream.beginText();
            stream.setFont(font, size);
            stream.setNonStrokingColor(color);
            stream.newLineAtOffset(x, y);
            stream.showText(text);
            stream.endText();
        } catch (IOException exception) {
            throw new DocumentGenerationException("The PDF document could not be drawn", exception);
        }
    }

    public float textWidth(PDFont font, float size, String value) {
        try {
            return font.getStringWidth(visible(font, value)) / 1000f * size;
        } catch (IOException exception) {
            throw new DocumentGenerationException("The PDF document could not be measured", exception);
        }
    }

    public List<String> wrap(PDFont font, float size, String value, float maxWidth) {
        String text = value == null ? "" : value.trim();
        List<String> lines = new ArrayList<>();
        if (text.isEmpty()) {
            return lines;
        }
        StringBuilder current = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (textWidth(font, size, candidate) <= maxWidth) {
                current.setLength(0);
                current.append(candidate);
                continue;
            }
            if (!current.isEmpty()) {
                lines.add(current.toString());
                current.setLength(0);
            }
            if (textWidth(font, size, word) <= maxWidth) {
                current.append(word);
                continue;
            }
            lines.addAll(splitLongWord(font, size, word, maxWidth));
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }

    public byte[] toBytes() {
        try {
            closeStream();
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new DocumentGenerationException("The PDF document could not be written", exception);
        }
    }

    @Override
    public void close() {
        try {
            closeStream();
            document.close();
        } catch (IOException exception) {
            throw new DocumentGenerationException("The PDF document could not be closed", exception);
        }
    }

    private void newPage() throws IOException {
        closeStream();
        page = new PDPage(DrrasDocumentStyle.PAGE);
        document.addPage(page);
        stream = new PDPageContentStream(document, page);
    }

    private void closeStream() throws IOException {
        if (stream != null) {
            stream.close();
            stream = null;
        }
    }

    private List<String> splitLongWord(PDFont font, float size, String word, float maxWidth) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int index = 0; index < word.length(); index++) {
            String candidate = current.toString() + word.charAt(index);
            if (!current.isEmpty() && textWidth(font, size, candidate) > maxWidth) {
                parts.add(current.toString());
                current.setLength(0);
            }
            current.append(word.charAt(index));
        }
        if (!current.isEmpty()) {
            parts.add(current.toString());
        }
        return parts;
    }

    static String visible(PDFont font, String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        StringBuilder visible = new StringBuilder(value.length());
        value.codePoints().forEach(codePoint -> {
            String character = new String(Character.toChars(codePoint));
            if (encodes(font, character)) {
                visible.append(character);
            } else if (character.isBlank()) {
                visible.append(' ');
            } else {
                visible.append('?');
            }
        });
        return visible.toString();
    }

    private static boolean encodes(PDFont font, String character) {
        try {
            font.encode(character);
            return true;
        } catch (IOException | IllegalArgumentException exception) {
            return false;
        }
    }
}
