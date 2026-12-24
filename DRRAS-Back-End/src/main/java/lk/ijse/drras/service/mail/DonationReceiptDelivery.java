package lk.ijse.drras.service.mail;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.ReceiptEmailStatus;
import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Sends one confirmed receipt after the verified payment has committed.
 * Delivery failures are recorded and do not change the payment or donation status.
 */
@Service
@Slf4j
public class DonationReceiptDelivery {

    private final DonationPaymentRepository paymentRepository;
    private final DonationReceiptMailer receiptMailer;
    private final TransactionTemplate requiresNew;

    public DonationReceiptDelivery(
            DonationPaymentRepository paymentRepository,
            DonationReceiptMailer receiptMailer,
            PlatformTransactionManager transactionManager) {
        this.paymentRepository = paymentRepository;
        this.receiptMailer = receiptMailer;
        this.requiresNew = new TransactionTemplate(transactionManager);
        this.requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public void deliverVerifiedPayHereReceipt(UUID paymentId) {
        deliverConfirmedReceipt(paymentId);
    }

    public void deliverConfirmedReceipt(UUID paymentId) {
        if (paymentId == null) {
            return;
        }
        DonationPayment claimed;
        try {
            claimed = requiresNew.execute(status -> claim(paymentId));
        } catch (RuntimeException exception) {
            log.warn("Donation receipt email could not be claimed ({})", exception.getClass().getSimpleName());
            return;
        }
        if (claimed == null) {
            return;
        }
        ReceiptEmailStatus outcome;
        try {
            outcome = receiptMailer.deliverVerifiedReceipt(claimed);
        } catch (RuntimeException exception) {
            log.warn("Donation receipt email failed after payment commit ({})", exception.getClass().getSimpleName());
            outcome = ReceiptEmailStatus.FAILED;
        }
        ReceiptEmailStatus recorded = outcome == null ? ReceiptEmailStatus.FAILED : outcome;
        try {
            requiresNew.executeWithoutResult(status -> finish(paymentId, recorded));
        } catch (RuntimeException exception) {
            log.warn("Donation receipt email status could not be stored ({})", exception.getClass().getSimpleName());
        }
    }

    private DonationPayment claim(UUID paymentId) {
        DonationPayment payment = paymentRepository.findByIdForUpdate(paymentId).orElse(null);
        if (payment == null) {
            return null;
        }
        Donation donation = payment.getDonation();
        if (donation != null) {
            donation.getStatus();
            donation.getType();
            if (donation.getDonor() != null) {
                donation.getDonor().getEmail();
            }
        }
        if (payment.getStatus() == null
                || !payment.getStatus().countsAsReceivedFunds()
                || donation == null
                || donation.getType() != DonationType.MONEY
                || donation.getStatus() != DonationStatus.VERIFIED) {
            return null;
        }
        ReceiptEmailStatus previous = payment.getReceiptEmailStatus();
        if (previous == ReceiptEmailStatus.SENT
                || previous == ReceiptEmailStatus.SKIPPED
                || previous == ReceiptEmailStatus.SENDING) {
            log.info("Donation receipt email was already attempted for a verified payment");
            return null;
        }
        payment.setReceiptEmailStatus(ReceiptEmailStatus.SENDING);
        paymentRepository.saveAndFlush(payment);
        DonationPayment loaded = paymentRepository.findByIdWithDonationAndDonor(paymentId).orElse(null);
        if (loaded == null) {
            payment.setReceiptEmailStatus(ReceiptEmailStatus.FAILED);
            paymentRepository.saveAndFlush(payment);
        }
        return loaded;
    }

    private void finish(UUID paymentId, ReceiptEmailStatus outcome) {
        DonationPayment payment = paymentRepository.findByIdForUpdate(paymentId).orElse(null);
        if (payment == null) {
            return;
        }
        payment.setReceiptEmailStatus(outcome);
        if (outcome == ReceiptEmailStatus.SENT) {
            payment.setReceiptEmailSentAt(LocalDateTime.now());
        }
        paymentRepository.save(payment);
    }
}
