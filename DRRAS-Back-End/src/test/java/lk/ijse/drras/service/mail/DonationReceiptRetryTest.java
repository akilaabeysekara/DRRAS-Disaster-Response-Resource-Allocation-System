package lk.ijse.drras.service.mail;

import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DonationReceiptRetryTest {

    @Test
    void retriesFailedReceiptsWhenMailIsConfigured() {
        DonationPaymentRepository payments = mock(DonationPaymentRepository.class);
        DonationReceiptDelivery delivery = mock(DonationReceiptDelivery.class);
        EmailService emailService = mock(EmailService.class);
        UUID paymentId = UUID.fromString("22222222-2222-4222-8222-222222222222");
        when(emailService.isConfigured()).thenReturn(true);
        when(payments.findFailedConfirmedReceiptIds()).thenReturn(List.of(paymentId));

        new DonationReceiptRetry(payments, delivery, emailService).retryFailedReceiptsNow();

        verify(delivery).deliverConfirmedReceipt(paymentId);
    }

    @Test
    void doesNotRetryWhenMailIsNotConfigured() {
        DonationPaymentRepository payments = mock(DonationPaymentRepository.class);
        DonationReceiptDelivery delivery = mock(DonationReceiptDelivery.class);
        EmailService emailService = mock(EmailService.class);
        when(emailService.isConfigured()).thenReturn(false);

        new DonationReceiptRetry(payments, delivery, emailService).retryFailedReceiptsNow();

        verify(payments, never()).findFailedConfirmedReceiptIds();
        verify(delivery, never()).deliverConfirmedReceipt(org.mockito.ArgumentMatchers.any());
    }
}
