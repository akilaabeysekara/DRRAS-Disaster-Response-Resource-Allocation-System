package lk.ijse.drras.service.impl;

import lk.ijse.drras.entity.Donation;
import lk.ijse.drras.entity.DonationPayment;
import lk.ijse.drras.entity.Donor;
import lk.ijse.drras.enums.CurrencyType;
import lk.ijse.drras.enums.DonationStatus;
import lk.ijse.drras.enums.DonationType;
import lk.ijse.drras.enums.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class DonationReceiptMailerTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);

    @Test
    void sendsTheReceiptToTheDonorAndOmitsTheCardNumber() {
        DonationReceiptMailer mailer = mailer("smtp.example.com", "receipts@drras.dev");

        String sentTo = mailer.send(payment());

        assertThat(sentTo).isEqualTo("donor.akila@drras.dev");
        ArgumentCaptor<SimpleMailMessage> sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(sent.capture());
        SimpleMailMessage message = sent.getValue();
        assertThat(message.getTo()).containsExactly("donor.akila@drras.dev");
        assertThat(message.getFrom()).isEqualTo("receipts@drras.dev");
        assertThat(message.getSubject()).isEqualTo("DRRAS donation receipt CARD-4444-abc");
        assertThat(message.getText())
                .contains("Akila Donor")
                .contains("1500.0 LKR")
                .contains("Mastercard ending 4444")
                .contains("CARD-4444-abc")
                .doesNotContain("5555555555554444");
    }

    @Test
    void skipsSendingWhenMailIsNotConfigured() {
        DonationReceiptMailer mailer = mailer("", "");

        assertThat(mailer.send(payment())).isNull();
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void keepsGoingWhenTheMailServerRejectsTheMessage() {
        DonationReceiptMailer mailer = mailer("smtp.example.com", "receipts@drras.dev");
        doThrow(new MailSendException("mailbox unavailable")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThat(mailer.send(payment())).isNull();
    }

    private DonationReceiptMailer mailer(String host, String from) {
        return new DonationReceiptMailer(mailSender, host, from);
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
