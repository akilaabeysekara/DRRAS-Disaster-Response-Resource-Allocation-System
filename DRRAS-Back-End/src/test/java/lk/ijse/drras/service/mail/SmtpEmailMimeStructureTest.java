package lk.ijse.drras.service.mail;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.service.document.DocumentGenerationService;
import lk.ijse.drras.service.donation.DonationReceiptService;
import lk.ijse.drras.support.MimeAttachments;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SmtpEmailMimeStructureTest {

    @Test
    void passwordResetEmailShowsTheHostedLogoWithoutAnImagePart() throws Exception {
        MimeMessage mime = send(PasswordResetEmailComposer.compose(
                "ada@drras.dev",
                "https://drras.example/reset-password?token=secret-token",
                "20 minutes"));

        assertHostedHtmlMail(mime);
        assertThat(MimeAttachments.html(mime)).contains("Reset your password");
        assertThat(MimeAttachments.plainText(mime)).contains("Open this link to choose a new password");
    }

    @Test
    void pendingDonationEmailShowsTheHostedLogoWithoutAPdf() throws Exception {
        CapturingSender sender = new CapturingSender();
        SmtpEmailService smtp = new SmtpEmailService(sender, "smtp.example.com", "no-reply@drras.dev");
        DonationReceiptMailer mailer = new DonationReceiptMailer(
                smtp, receiptService(), "https://drras.example");

        assertThat(mailer.send(pendingPayment())).isEqualTo("ada@drras.dev");

        MimeMessage mime = sender.last;
        mime.saveChanges();
        assertHostedHtmlMail(mime);
        assertThat(MimeAttachments.html(mime)).contains("AWAITING VERIFICATION");
        assertThat(MimeAttachments.plainText(mime)).contains("awaiting verification");
    }

    @Test
    void verifiedDonationEmailShowsTheHostedLogoAndKeepsThePdfAsAnAttachment() throws Exception {
        CapturingSender sender = new CapturingSender();
        SmtpEmailService smtp = new SmtpEmailService(sender, "smtp.example.com", "no-reply@drras.dev");
        DonationReceiptMailer mailer = new DonationReceiptMailer(
                smtp, receiptService(), "https://drras.example");

        assertThat(mailer.deliverVerifiedReceipt(verifiedPayment()))
                .isEqualTo(lk.ijse.drras.enums.donation.ReceiptEmailStatus.SENT);

        MimeMessage mime = sender.last;
        mime.saveChanges();
        assertThat(mime.getContentType()).contains("multipart/mixed");
        MimeAttachments.requireHostedLogoMime(mime);
        byte[] pdf = MimeAttachments.requirePdf(mime, "DRRAS-Donation-Receipt.pdf");
        assertThat(MimeAttachments.pdfText(pdf)).contains("Akila Donor").contains("CONFIRMED / VERIFIED");
        assertThat(MimeAttachments.html(mime)).contains("Donation payment receipt");
        assertThat(MimeAttachments.plainText(mime)).contains("SUCCESSFUL / VERIFIED");
    }

    @Test
    void donationReceiptEmailShowsTheHostedLogoAndKeepsThePdfDownloadable() throws Exception {
        DonationPayment payment = verifiedPayment();
        var receipt = new DocumentGenerationService()
                .generateDonationReceipt(
                        lk.ijse.drras.service.document.receipt.DonationReceiptSnapshot.from(
                                payment.getDonation(), payment));
        EmailMessage message = DonationReceiptEmailComposer.compose(
                "ada@drras.dev", payment, "https://drras.example")
                .withAttachment(new EmailAttachment(receipt.filename(), receipt.contentType(), receipt.content()));

        MimeMessage mime = send(message);

        assertThat(mime.getContentType()).contains("multipart/mixed");
        MimeAttachments.requireHostedLogoMime(mime);
        MimeAttachments.requirePdf(mime, "DRRAS-Donation-Receipt.pdf");
        assertThat(MimeAttachments.html(mime)).contains(DrrasEmailLogo.PUBLIC_SRC);
        assertThat(MimeAttachments.plainText(mime)).contains("DRRAS - Disaster Response");
    }

    private static void assertHostedHtmlMail(MimeMessage mime) throws Exception {
        mime.saveChanges();
        assertThat(mime.getContentType()).contains("multipart/");
        assertThat(mime.getContentType()).doesNotContain("multipart/related");
        MimeAttachments.requireHostedLogoMime(mime);
    }

    private static MimeMessage send(EmailMessage message) {
        CapturingSender sender = new CapturingSender();
        SmtpEmailService smtp = new SmtpEmailService(sender, "smtp.example.com", "no-reply@drras.dev");
        assertThat(smtp.send(message)).isTrue();
        return sender.last;
    }

    private static DonationReceiptService receiptService() {
        return new DonationReceiptService(null, null, new DocumentGenerationService(), null);
    }

    private static DonationPayment pendingPayment() {
        Donor donor = new Donor();
        donor.setName("Akila Donor");
        donor.setEmail("ada@drras.dev");
        Donation donation = new Donation();
        donation.setType(DonationType.MONEY);
        donation.setStatus(DonationStatus.PENDING);
        donation.setDonor(donor);
        DonationPayment payment = new DonationPayment();
        payment.setDonation(donation);
        payment.setAmount(150.0);
        payment.setCurrency(CurrencyType.LKR);
        payment.setPaymentMethod(PaymentMethod.CASH);
        payment.setStatus(PaymentStatus.RECORDED);
        payment.setTransactionReference("CASH-MIME");
        return payment;
    }

    private static DonationPayment verifiedPayment() {
        DonationPayment payment = pendingPayment();
        payment.getDonation().setId(UUID.fromString("11111111-1111-4111-8111-111111111111"));
        payment.getDonation().setStatus(DonationStatus.VERIFIED);
        payment.setId(UUID.fromString("22222222-2222-4222-8222-222222222222"));
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setCardBrand("VISA");
        payment.setCardLast4("1292");
        payment.setGatewayPaymentId("PH-1");
        payment.setCreatedAt(LocalDateTime.of(2026, 12, 23, 10, 36));
        payment.setUpdatedAt(LocalDateTime.of(2026, 12, 23, 10, 36));
        return payment;
    }

    private static final class CapturingSender implements JavaMailSender {
        private MimeMessage last;

        @Override
        public MimeMessage createMimeMessage() {
            return new MimeMessage((Session) null);
        }

        @Override
        public MimeMessage createMimeMessage(java.io.InputStream contentStream) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void send(MimeMessage mimeMessage) {
            last = mimeMessage;
        }

        @Override
        public void send(MimeMessage... mimeMessages) {
            last = mimeMessages[0];
        }

        @Override
        public void send(org.springframework.mail.SimpleMailMessage simpleMessage) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void send(org.springframework.mail.SimpleMailMessage... simpleMessages) {
            throw new UnsupportedOperationException();
        }
    }
}
