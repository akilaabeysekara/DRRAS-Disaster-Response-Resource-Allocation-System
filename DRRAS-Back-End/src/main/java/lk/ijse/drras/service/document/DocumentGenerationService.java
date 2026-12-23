package lk.ijse.drras.service.document;

import lk.ijse.drras.enums.document.DocumentType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.DocumentGenerationException;
import lk.ijse.drras.service.document.receipt.DonationReceiptSnapshot;
import lk.ijse.drras.service.document.receipt.DonationReceiptTemplate;
import org.springframework.stereotype.Service;

/**
 * Central in-memory document generation. Donation receipts are implemented now.
 * Later operational reports reuse this service, {@link DocumentType}, and the PDF helpers.
 */
@Service
public class DocumentGenerationService {

    public static final String DONATION_RECEIPT_FILENAME = "DRRAS-Donation-Receipt.pdf";

    public GeneratedDocument generateDonationReceipt(DonationReceiptSnapshot snapshot) {
        if (snapshot == null) {
            throw new CustomException("Payment information is incomplete");
        }
        try {
            byte[] pdf = DonationReceiptTemplate.render(snapshot);
            if (pdf.length < 5 || pdf[0] != '%' || pdf[1] != 'P' || pdf[2] != 'D' || pdf[3] != 'F') {
                throw new DocumentGenerationException("The donation receipt could not be generated");
            }
            return new GeneratedDocument(
                    DocumentType.DONATION_RECEIPT,
                    DONATION_RECEIPT_FILENAME,
                    GeneratedDocument.PDF_CONTENT_TYPE,
                    pdf);
        } catch (CustomException | DocumentGenerationException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new DocumentGenerationException("The donation receipt could not be generated", exception);
        }
    }
}
