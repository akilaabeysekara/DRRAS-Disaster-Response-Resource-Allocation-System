package lk.ijse.drras.service.mail;

import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Retries confirmed receipt emails that previously failed after the payment
 * was already verified. A later successful send still records SENT.
 */
@Component
@Slf4j
public class DonationReceiptRetry {

    private final DonationPaymentRepository paymentRepository;
    private final DonationReceiptDelivery receiptDelivery;
    private final EmailService emailService;

    public DonationReceiptRetry(
            DonationPaymentRepository paymentRepository,
            DonationReceiptDelivery receiptDelivery,
            EmailService emailService) {
        this.paymentRepository = paymentRepository;
        this.receiptDelivery = receiptDelivery;
        this.emailService = emailService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void retryFailedReceipts() {
        Thread retry = new Thread(this::retryFailedReceiptsNow, "drras-receipt-retry");
        retry.setDaemon(true);
        retry.start();
    }

    void retryFailedReceiptsNow() {
        if (!emailService.isConfigured()) {
            return;
        }
        List<UUID> failed = paymentRepository.findFailedConfirmedReceiptIds();
        if (failed.isEmpty()) {
            return;
        }
        log.info("Retrying {} donation receipt email(s) that previously failed", failed.size());
        for (UUID paymentId : failed) {
            try {
                receiptDelivery.deliverConfirmedReceipt(paymentId);
            } catch (RuntimeException exception) {
                log.warn("Donation receipt email retry failed ({})", exception.getClass().getSimpleName());
            }
        }
    }
}
