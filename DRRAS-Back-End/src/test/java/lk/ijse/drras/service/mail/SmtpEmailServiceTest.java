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
import lk.ijse.drras.service.document.GeneratedDocument;
import lk.ijse.drras.service.document.receipt.DonationReceiptSnapshot;
import lk.ijse.drras.support.MimeAttachments;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SmtpEmailServiceTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);

    @Test
    void sendsPlainTextWhenMailIsConfigured() throws Exception {
        MimeMessage mime = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);
        SmtpEmailService service = new SmtpEmailService(mailSender, "smtp.example.com", "no-reply@drras.dev");

        boolean sent = service.send(EmailMessage.text("ada@drras.dev", "Hello", "Plain body"));

        assertThat(sent).isTrue();
        assertThat(service.isConfigured()).isTrue();
        verify(mailSender).send(mime);
        assertThat(mime.getSubject()).isEqualTo("Hello");
        assertThat(mime.getFrom()[0].toString()).contains("DRRAS").contains("no-reply@drras.dev");
        assertThat(mime.getAllRecipients()[0].toString()).isEqualTo("ada@drras.dev");
        mime.saveChanges();
        assertThat(mime.getContentType()).doesNotContain("multipart");
        assertThat(mime.getContent().toString()).isEqualTo("Plain body");
    }

    @Test
    void sendsHtmlAndUsesAConfiguredSenderName() throws Exception {
        MimeMessage mime = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);
        SmtpEmailService service = new SmtpEmailService(
                mailSender, "smtp-relay.brevo.com", "noreply@mail.drras.akilaabeysekara.com", "DRRAS Alerts");

        boolean sent = service.send(PasswordResetEmailComposer.compose(
                "ada@drras.dev",
                "https://drras.example/reset-password?token=secret-token",
                "20 minutes"));

        assertThat(sent).isTrue();
        assertThat(mime.getFrom()[0].toString()).contains("DRRAS Alerts");
        mime.saveChanges();
        assertThat(mime.getContentType()).contains("multipart");
        assertThat(MimeAttachments.html(mime))
                .contains(DrrasEmailLogo.PUBLIC_SRC)
                .contains("Reset your password")
                .contains("20 minutes")
                .contains("If you did not request a password reset");
        MimeAttachments.requireHostedLogo(mime);
        verify(mailSender).send(mime);
    }

    @Test
    void attachesAReadablePdfReceiptToTheMimeMessage() throws Exception {
        MimeMessage mime = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);
        SmtpEmailService service = new SmtpEmailService(mailSender, "smtp.example.com", "no-reply@drras.dev");
        GeneratedDocument receipt = new DocumentGenerationService()
                .generateDonationReceipt(DonationReceiptSnapshot.from(donation(), payment()));
        EmailMessage message = new EmailMessage(
                "ada@drras.dev",
                "DRRAS - Donation Payment Receipt",
                "Plain body",
                "<p>HTML body</p><img src=\"" + DrrasEmailLogo.PUBLIC_SRC + "\" alt=\"DRRAS logo\">")
                .withAttachment(new EmailAttachment(receipt.filename(), receipt.contentType(), receipt.content()));

        boolean sent = service.send(message);

        assertThat(sent).isTrue();
        byte[] pdf = MimeAttachments.requirePdf(mime, "DRRAS-Donation-Receipt.pdf");
        assertThat(MimeAttachments.pdfText(pdf)).contains("Akila Donor").contains("1500.00").contains("CONFIRMED / VERIFIED");
        assertThat(MimeAttachments.pdfHasImage(pdf)).isTrue();
        MimeAttachments.requireHostedLogo(mime);
        assertThat(MimeAttachments.html(mime)).contains(DrrasEmailLogo.PUBLIC_SRC);
        verify(mailSender).send(mime);
    }

    @Test
    void doesNotSendWhenTheHostOrSenderIsMissing() {
        SmtpEmailService service = new SmtpEmailService(mailSender, " ", "");

        assertThat(service.isConfigured()).isFalse();
        assertThat(service.send(EmailMessage.text("ada@drras.dev", "Hello", "Plain body"))).isFalse();
        verify(mailSender, never()).createMimeMessage();
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void reportsFailureWhenTheTransportRejectsTheMessage() throws Exception {
        MimeMessage mime = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);
        doThrow(new MailSendException("535 authentication failed")).when(mailSender).send(any(MimeMessage.class));
        SmtpEmailService service = new SmtpEmailService(mailSender, "smtp.example.com", "no-reply@drras.dev");

        assertThat(service.send(PasswordResetEmailComposer.compose(
                "ada@drras.dev",
                "https://drras.example/reset-password?token=secret-token",
                "20 minutes"))).isFalse();
    }

    @Test
    void deliveryLogsDoNotIncludeTheMessageBody() throws Exception {
        String source = Files.readString(Path.of("src/main/java/lk/ijse/drras/service/mail/SmtpEmailService.java"));
        for (String line : source.split("\n")) {
            if (line.contains("log.")) {
                assertThat(line).doesNotContain("getMessage()").doesNotContain("text()").doesNotContain("html()");
            }
        }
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
