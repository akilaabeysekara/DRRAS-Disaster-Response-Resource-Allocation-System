package lk.ijse.drras.service.document.receipt;

import lk.ijse.drras.service.document.pdf.DrrasDocumentStyle;
import lk.ijse.drras.service.document.pdf.PdfCanvas;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.util.List;
import java.util.Locale;

/**
 * Professional A4 donation receipt. Labels come from {@link DonationReceiptCopy}.
 */
public final class DonationReceiptTemplate {

    private DonationReceiptTemplate() {
    }

    public static byte[] render(DonationReceiptSnapshot snapshot) {
        DonationReceiptCopy copy = DonationReceiptCopy.english();
        try (PdfCanvas canvas = PdfCanvas.open()) {
            canvas.metadata(
                    DrrasDocumentStyle.BRAND + " " + copy.title() + " " + snapshot.receiptNumber(),
                    copy.title(),
                    snapshot.receiptNumber());
            draw(canvas, snapshot, copy);
            return canvas.toBytes();
        }
    }

    private static void draw(PdfCanvas canvas, DonationReceiptSnapshot snapshot, DonationReceiptCopy copy) {
        DrrasDocumentStyle.Fonts fonts = canvas.fonts();
        float width = canvas.pageWidth();
        float height = canvas.pageHeight();
        float margin = DrrasDocumentStyle.MARGIN;
        float contentWidth = width - (margin * 2);

        canvas.fill(DrrasDocumentStyle.NAVY, 0, height - 108, width, 108);
        canvas.fill(DrrasDocumentStyle.BLUE, 0, height - 114, width, 6);
        PDImageXObject logo = canvas.logo();
        float logoSize = 56f;
        canvas.image(logo, margin, height - 86, logoSize, logoSize);
        float textX = margin + logoSize + 14;
        canvas.text(fonts.bold(), 22, DrrasDocumentStyle.WHITE, textX, height - 52, DrrasDocumentStyle.BRAND);
        canvas.text(fonts.regular(), 10, DrrasDocumentStyle.WHITE, textX, height - 72, DrrasDocumentStyle.BRAND_FULL);
        canvas.text(fonts.regular(), 9, DrrasDocumentStyle.WHITE, textX, height - 90, copy.title().toUpperCase(Locale.ROOT));

        float y = height - 150;
        canvas.text(fonts.bold(), 18, DrrasDocumentStyle.NAVY, margin, y, copy.title());
        y -= 28;
        canvas.fill(DrrasDocumentStyle.PANEL, margin, y - 36, contentWidth, 48);
        labelValue(canvas, fonts, margin + 14, y - 8, copy.receiptNumber(), snapshot.receiptNumber());
        labelValue(canvas, fonts, margin + 14, y - 26, copy.donationReference(), snapshot.donationReference());

        y -= 68;
        y = section(canvas, fonts, margin, y, contentWidth, copy.donorSection());
        y = row(canvas, fonts, margin, y, contentWidth, copy.donorName(), snapshot.donorName());
        y = row(canvas, fonts, margin, y, contentWidth, copy.donorEmail(), snapshot.donorEmail());
        if (!snapshot.donorPhone().isBlank()) {
            y = row(canvas, fonts, margin, y, contentWidth, copy.donorPhone(), snapshot.donorPhone());
        }

        y -= 12;
        y = section(canvas, fonts, margin, y, contentWidth, copy.paymentSection());
        y = row(canvas, fonts, margin, y, contentWidth, copy.amount(), snapshot.amount() + " " + snapshot.currency());
        y = row(canvas, fonts, margin, y, contentWidth, copy.currency(), snapshot.currency());
        y = row(canvas, fonts, margin, y, contentWidth, copy.donationDate(), snapshot.donationDate());
        y = row(canvas, fonts, margin, y, contentWidth, copy.paymentMethod(), snapshot.paymentMethod());
        y = row(canvas, fonts, margin, y, contentWidth, copy.transactionReference(), snapshot.transactionReference());
        y = row(canvas, fonts, margin, y, contentWidth, copy.paymentStatus(), snapshot.paymentStatus());

        y -= 18;
        canvas.fill(DrrasDocumentStyle.PANEL, margin, y - 28, contentWidth, 40);
        canvas.text(fonts.bold(), 12, DrrasDocumentStyle.CONFIRMED, margin + 14, y - 12, snapshot.paymentStatus());

        y -= 64;
        y = paragraph(canvas, fonts.regular(), 10, DrrasDocumentStyle.SLATE, margin, y, contentWidth, copy.thankYou());
        y -= 10;
        paragraph(canvas, fonts.regular(), 9, DrrasDocumentStyle.MUTED, margin, y, contentWidth, copy.electronicStatement());

        canvas.line(DrrasDocumentStyle.LINE, margin, 52, width - margin, 52);
        canvas.text(fonts.regular(), 8, DrrasDocumentStyle.MUTED, margin, 36, copy.footer());
        String page = "1 / 1";
        float pageWidth = canvas.textWidth(fonts.regular(), 8, page);
        canvas.text(fonts.regular(), 8, DrrasDocumentStyle.MUTED, width - margin - pageWidth, 36, page);
    }

    private static void labelValue(
            PdfCanvas canvas,
            DrrasDocumentStyle.Fonts fonts,
            float x,
            float y,
            String label,
            String value) {
        canvas.text(fonts.regular(), 8, DrrasDocumentStyle.MUTED, x, y, label);
        canvas.text(fonts.bold(), 10, DrrasDocumentStyle.NAVY, x + 150, y, value);
    }

    private static float section(
            PdfCanvas canvas,
            DrrasDocumentStyle.Fonts fonts,
            float x,
            float y,
            float width,
            String title) {
        canvas.text(fonts.bold(), 11, DrrasDocumentStyle.NAVY, x, y, title);
        canvas.line(DrrasDocumentStyle.LINE, x, y - 6, x + width, y - 6);
        return y - 24;
    }

    private static float row(
            PdfCanvas canvas,
            DrrasDocumentStyle.Fonts fonts,
            float x,
            float y,
            float width,
            String label,
            String value) {
        canvas.text(fonts.regular(), 9, DrrasDocumentStyle.MUTED, x, y, label);
        List<String> lines = canvas.wrap(fonts.bold(), 10, value, width - 190);
        float lineY = y;
        for (String line : lines) {
            canvas.text(fonts.bold(), 10, DrrasDocumentStyle.SLATE, x + 190, lineY, line);
            lineY -= 14;
        }
        return Math.min(y - 20, lineY - 6);
    }

    private static float paragraph(
            PdfCanvas canvas,
            PDFont font,
            float size,
            java.awt.Color color,
            float x,
            float y,
            float width,
            String text) {
        float lineY = y;
        for (String line : canvas.wrap(font, size, text, width)) {
            canvas.text(font, size, color, x, lineY, line);
            lineY -= size + 4;
        }
        return lineY;
    }
}
