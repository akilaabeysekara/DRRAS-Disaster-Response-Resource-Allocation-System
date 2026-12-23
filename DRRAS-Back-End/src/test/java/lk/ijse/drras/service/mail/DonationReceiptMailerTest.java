package lk.ijse.drras.service.mail;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.enums.donation.ReceiptEmailStatus;
import lk.ijse.drras.service.document.DocumentGenerationService;
import lk.ijse.drras.service.donation.DonationReceiptService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DonationReceiptMailerTest {

    private final EmailService emailService = mock(EmailService.class);
    private final DonationReceiptService donationReceiptService = new DonationReceiptService(
            null, null, new DocumentGenerationService(), null);
    private final DonationReceiptMailer mailer =
            new DonationReceiptMailer(emailService, donationReceiptService, "https://drras.akilaabeysekara.com");

    @Test
    void sendsTheReceiptToTheDonorAndOmitsTheCardNumber() {
        when(emailService.isConfigured()).thenReturn(true);
        when(emailService.send(any(EmailMessage.class))).thenReturn(true);

        String sentTo = mailer.send(payment());

        assertThat(sentTo).isEqualTo("donor.akila@drras.dev");
        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailService).send(sent.capture());
        EmailMessage message = sent.getValue();
        assertThat(message.to()).isEqualTo("donor.akila@drras.dev");
        assertThat(message.subject()).isEqualTo("DRRAS donation receipt CARD-4444-abc");
        assertThat(message.text())
                .contains("Akila Donor")
                .contains("1500.00 LKR")
                .contains("Mastercard ending 4444")
                .contains("CARD-4444-abc")
                .contains("awaiting verification")
                .contains("AWAITING VERIFICATION")
                .contains("not yet treated as received")
                .doesNotContain("SUCCESSFUL / VERIFIED")
                .doesNotContain("5555555555554444");
        assertThat(message.html())
                .contains("cid:drras-logo")
                .contains("align=\"right\"")
                .contains("Donation payment awaiting verification")
                .contains("awaiting verification")
                .contains("AWAITING VERIFICATION")
                .doesNotContain("SUCCESSFUL / VERIFIED");
        assertThat(message.html().split("<img", -1)).hasSize(2);
        assertThat(message.attachments()).isEmpty();
    }

    @Test
    void skipsSendingWhenMailIsNotConfigured() {
        when(emailService.isConfigured()).thenReturn(false);

        assertThat(mailer.send(payment())).isNull();
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void confirmedCardReceiptUsesTheProfessionalVerifiedTemplate() {
        when(emailService.isConfigured()).thenReturn(true);
        when(emailService.send(any(EmailMessage.class))).thenReturn(true);
        DonationPayment payment = verifiedPayment();

        assertThat(mailer.deliverVerifiedReceipt(payment)).isEqualTo(ReceiptEmailStatus.SENT);

        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailService).send(sent.capture());
        EmailMessage message = sent.getValue();
        assertThat(message.subject()).isEqualTo("DRRAS - Donation Payment Receipt");
        assertThat(message.to()).isEqualTo("donor.akila@drras.dev");
        assertThat(message.text())
                .contains("Akila Donor")
                .contains("1500.00")
                .contains("LKR")
                .contains("Mastercard ending 4444")
                .contains("PH-998877")
                .contains(payment.getDonation().getId().toString())
                .contains("SUCCESSFUL / VERIFIED")
                .contains("Thank you for supporting the Disaster Response & Resource Allocation System (DRRAS).")
                .contains("https://drras.akilaabeysekara.com")
                .doesNotContain("5555555555554444")
                .doesNotContain("1229")
                .doesNotContain("payhere-merchant-secret");
        assertThat(message.html())
                .contains("DRRAS logo")
                .contains("cid:drras-logo")
                .contains("align=\"right\"")
                .contains("width=device-width")
                .contains("Akila Donor")
                .contains("1500.00")
                .contains("SUCCESSFUL / VERIFIED")
                .contains("PH-998877")
                .doesNotContain("https://drras.akilaabeysekara.com/images/drras-logo.png")
                .doesNotContain("5555555555554444")
                .doesNotContain("payhere-merchant-secret");
        assertThat(message.html().split("<img", -1)).hasSize(2);
        assertThat(message.attachments()).hasSize(1);
        assertThat(message.attachments().get(0).filename()).isEqualTo("DRRAS-Donation-Receipt.pdf");
        assertThat(message.attachments().get(0).contentType()).isEqualTo("application/pdf");
        assertThat(new String(message.attachments().get(0).content(), 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void verifiedReceiptEmailIsNotSentWithoutThePdf() {
        DonationReceiptService failingReceipts = mock(DonationReceiptService.class);
        when(failingReceipts.generateConfirmed(any(DonationPayment.class))).thenThrow(new IllegalStateException("pdf"));
        DonationReceiptMailer failingMailer =
                new DonationReceiptMailer(emailService, failingReceipts, "https://drras.akilaabeysekara.com");
        when(emailService.isConfigured()).thenReturn(true);

        assertThat(failingMailer.deliverVerifiedReceipt(verifiedPayment())).isEqualTo(ReceiptEmailStatus.FAILED);
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void pendingCashReceiptDoesNotAttachAConfirmedPdf() {
        when(emailService.isConfigured()).thenReturn(true);
        when(emailService.send(any(EmailMessage.class))).thenReturn(true);
        DonationPayment payment = payment();
        payment.setPaymentMethod(lk.ijse.drras.enums.donation.PaymentMethod.CASH);
        payment.setCardBrand(null);
        payment.setCardLast4(null);
        payment.setStatus(PaymentStatus.RECORDED);

        assertThat(mailer.send(payment)).isEqualTo("donor.akila@drras.dev");
        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailService).send(sent.capture());
        assertThat(sent.getValue().attachments()).isEmpty();
        assertThat(sent.getValue().text())
                .contains("awaiting verification")
                .contains("RECORDED / AWAITING VERIFICATION")
                .doesNotContain("SUCCESSFUL / VERIFIED");
        assertThat(sent.getValue().html())
                .contains("cid:drras-logo")
                .contains("PENDING")
                .doesNotContain("SUCCESSFUL / VERIFIED");
    }

    @Test
    void skipsAMissingOrInvalidDonorEmail() {
        when(emailService.isConfigured()).thenReturn(true);
        DonationPayment missing = verifiedPayment();
        missing.getDonation().getDonor().setEmail(" ");
        DonationPayment invalid = verifiedPayment();
        invalid.getDonation().getDonor().setEmail("not-an-email");

        assertThat(mailer.deliverVerifiedReceipt(missing)).isEqualTo(ReceiptEmailStatus.SKIPPED);
        assertThat(mailer.deliverVerifiedReceipt(invalid)).isEqualTo(ReceiptEmailStatus.SKIPPED);
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void doesNotSendAVerifiedReceiptForAPendingPayment() {
        when(emailService.isConfigured()).thenReturn(true);
        DonationPayment payment = payment();
        payment.setStatus(PaymentStatus.PENDING);

        assertThat(mailer.deliverVerifiedReceipt(payment)).isEqualTo(ReceiptEmailStatus.SKIPPED);
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void keepsGoingWhenTheMailServerRejectsTheMessage() {
        when(emailService.isConfigured()).thenReturn(true);
        when(emailService.send(any(EmailMessage.class))).thenReturn(false);

        assertThat(mailer.send(payment())).isNull();
        assertThat(mailer.deliverVerifiedReceipt(verifiedPayment())).isEqualTo(ReceiptEmailStatus.FAILED);
    }

    private static DonationPayment verifiedPayment() {
        DonationPayment payment = payment();
        payment.setId(UUID.fromString("22222222-2222-4222-8222-222222222222"));
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setGatewayPaymentId("PH-998877");
        payment.getDonation().setStatus(DonationStatus.VERIFIED);
        payment.getDonation().setId(UUID.fromString("11111111-1111-4111-8111-111111111111"));
        payment.setCreatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        payment.setUpdatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        return payment;
    }

    private static DonationPayment payment() {
        Donor donor = new Donor();
        donor.setName("Akila Donor");
        donor.setEmail("donor.akila@drras.dev");
        Donation donation = new Donation();
        donation.setType(DonationType.MONEY);
        donation.setStatus(DonationStatus.PENDING);
        donation.setDonor(donor);
        DonationPayment payment = new DonationPayment();
        payment.setDonation(donation);
        payment.setId(UUID.fromString("22222222-2222-4222-8222-222222222222"));
        payment.setAmount(1500.0);
        payment.setCurrency(CurrencyType.LKR);
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setCardBrand("MASTERCARD");
        payment.setCardLast4("4444");
        payment.setTransactionReference("CARD-4444-abc");
        return payment;
    }
}
