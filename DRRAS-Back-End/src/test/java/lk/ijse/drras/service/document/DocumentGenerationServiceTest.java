package lk.ijse.drras.service.document;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.enums.document.DocumentType;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.service.document.receipt.DonationReceiptSnapshot;
import lk.ijse.drras.support.MimeAttachments;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentGenerationServiceTest {

    private final DocumentGenerationService documents = new DocumentGenerationService();

    @Test
    void generatesAPdfDonationReceiptFromStoredValues() throws Exception {
        DonationReceiptSnapshot snapshot = DonationReceiptSnapshot.from(donation(), payment());

        GeneratedDocument document = documents.generateDonationReceipt(snapshot);

        assertThat(document.type()).isEqualTo(DocumentType.DONATION_RECEIPT);
        assertThat(document.filename()).isEqualTo("DRRAS-Donation-Receipt.pdf");
        assertThat(document.contentType()).isEqualTo("application/pdf");
        assertThat(new String(document.content(), 0, 4)).isEqualTo("%PDF");

        try (PDDocument pdf = Loader.loadPDF(document.content())) {
            String text = new PDFTextStripper().getText(pdf);
            assertThat(pdf.getDocumentInformation().getAuthor()).isEqualTo("DRRAS");
            assertThat(pdf.getDocumentInformation().getTitle()).contains(snapshot.receiptNumber());
            assertThat(text)
                    .contains("DRRAS")
                    .contains("Disaster Response")
                    .contains("Donation Receipt")
                    .contains(snapshot.receiptNumber())
                    .contains("11111111-1111-4111-8111-111111111111")
                    .contains("Akila Donor")
                    .contains("donor.akila@drras.dev")
                    .contains("1500.00")
                    .contains("LKR")
                    .contains("Mastercard ending 4444")
                    .contains("PH-998877")
                    .contains("CONFIRMED / VERIFIED")
                    .contains("generated electronically")
                    .doesNotContain("5555555555554444");
            assertThat(MimeAttachments.pdfHasImage(document.content())).isTrue();
        }
    }

    @Test
    void regeneratingTheSamePaymentKeepsTheReceiptNumber() {
        DonationPayment payment = payment();
        String first = DonationReceiptSnapshot.from(donation(), payment).receiptNumber();
        String second = DonationReceiptSnapshot.from(donation(), payment).receiptNumber();

        assertThat(first).isEqualTo(second);
        assertThat(first).isEqualTo("DRRAS-RCP-22222222222242228222222222222222");
        assertThat(documents.generateDonationReceipt(DonationReceiptSnapshot.from(donation(), payment)).content())
                .isNotEmpty();
    }

    @Test
    void differentPaymentsReceiveDifferentReceiptNumbers() {
        DonationPayment first = payment();
        DonationPayment second = payment();
        second.setId(UUID.fromString("33333333-3333-4333-8333-333333333333"));

        assertThat(DonationReceiptSnapshot.receiptNumber(first.getId()))
                .isNotEqualTo(DonationReceiptSnapshot.receiptNumber(second.getId()));
    }

    @Test
    void rejectsAPendingPayment() {
        Donation donation = donation();
        donation.setStatus(DonationStatus.PENDING);
        DonationPayment payment = payment();
        payment.setStatus(PaymentStatus.PENDING);

        assertThatThrownBy(() -> DonationReceiptSnapshot.from(donation, payment))
                .isInstanceOf(CustomException.class)
                .hasMessage("A confirmed receipt is available after the payment is verified");
    }

    @Test
    void rejectsMissingDonorInformation() {
        Donation donation = donation();
        donation.getDonor().setName(" ");

        assertThatThrownBy(() -> DonationReceiptSnapshot.from(donation, payment()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Donor information is incomplete");
    }

    @Test
    void rejectsAMissingSnapshot() {
        assertThatThrownBy(() -> documents.generateDonationReceipt(null))
                .isInstanceOf(CustomException.class)
                .hasMessage("Payment information is incomplete");
    }

    private static Donation donation() {
        Donor donor = new Donor();
        donor.setName("Akila Donor");
        donor.setEmail("donor.akila@drras.dev");
        donor.setPhone("0771234567");
        Donation donation = new Donation();
        donation.setId(UUID.fromString("11111111-1111-4111-8111-111111111111"));
        donation.setType(DonationType.MONEY);
        donation.setStatus(DonationStatus.VERIFIED);
        donation.setDonor(donor);
        donation.setCreatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        donation.setUpdatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        return donation;
    }

    private static DonationPayment payment() {
        DonationPayment payment = new DonationPayment();
        payment.setId(UUID.fromString("22222222-2222-4222-8222-222222222222"));
        payment.setDonation(donation());
        payment.setAmount(1500.0);
        payment.setCurrency(CurrencyType.LKR);
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setCardBrand("MASTERCARD");
        payment.setCardLast4("4444");
        payment.setTransactionReference("CARD-4444-abc");
        payment.setGatewayPaymentId("PH-998877");
        payment.setCreatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        payment.setUpdatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        return payment;
    }
}
