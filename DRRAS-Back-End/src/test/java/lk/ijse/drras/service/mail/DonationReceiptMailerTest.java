package lk.ijse.drras.service.mail;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.service.mail.EmailMessage;
import lk.ijse.drras.service.mail.EmailService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DonationReceiptMailerTest {

    private final EmailService emailService = mock(EmailService.class);
    private final DonationReceiptMailer mailer = new DonationReceiptMailer(emailService);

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
                .contains("An officer confirms the payment before it is treated as received.")
                .doesNotContain("5555555555554444");
        assertThat(message.html()).isNull();
    }

    @Test
    void skipsSendingWhenMailIsNotConfigured() {
        when(emailService.isConfigured()).thenReturn(false);

        assertThat(mailer.send(payment())).isNull();
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void confirmedCardReceiptNamesPayHereAndKeepsTheCardMasked() {
        when(emailService.isConfigured()).thenReturn(true);
        when(emailService.send(any(EmailMessage.class))).thenReturn(true);
        DonationPayment payment = payment();
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.getDonation().setStatus(DonationStatus.VERIFIED);

        mailer.send(payment);

        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailService).send(sent.capture());
        assertThat(sent.getValue().text())
                .contains("PayHere confirmed this card payment")
                .contains("Mastercard ending 4444")
                .contains("VERIFIED")
                .doesNotContain("An officer confirms the payment")
                .doesNotContain("5555555555554444")
                .doesNotContain("payhere-merchant-secret");
    }

    @Test
    void keepsGoingWhenTheMailServerRejectsTheMessage() {
        when(emailService.isConfigured()).thenReturn(true);
        when(emailService.send(any(EmailMessage.class))).thenReturn(false);

        assertThat(mailer.send(payment())).isNull();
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
        payment.setAmount(1500.0);
        payment.setCurrency(CurrencyType.LKR);
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setCardBrand("MASTERCARD");
        payment.setCardLast4("4444");
        payment.setTransactionReference("CARD-4444-abc");
        return payment;
    }
}
