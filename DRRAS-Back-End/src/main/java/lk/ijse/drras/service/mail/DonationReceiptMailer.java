package lk.ijse.drras.service.mail;

import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.enums.donation.CardBrand;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.service.mail.EmailMessage;
import lk.ijse.drras.service.mail.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Emails a donation receipt. The message carries the brand and last four digits only.
 */
@Component
@Slf4j
public class DonationReceiptMailer {

    private final EmailService emailService;

    public DonationReceiptMailer(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * @return the address the receipt was sent to, or null when it was not sent
     */
    public String send(DonationPayment payment) {
        Donor donor = payment.getDonation() == null ? null : payment.getDonation().getDonor();
        String to = donor == null || donor.getEmail() == null ? "" : donor.getEmail().trim();
        if (to.isBlank() || !emailService.isConfigured()) {
            log.info("Donation receipt email was not sent because mail is not configured");
            return null;
        }
        boolean sent = emailService.send(EmailMessage.text(
                to,
                "DRRAS donation receipt " + payment.getTransactionReference(),
                body(donor, payment)));
        if (!sent) {
            log.warn("Donation receipt email failed");
            return null;
        }
        return to;
    }

    private static String body(Donor donor, DonationPayment payment) {
        String name = donor.getName() == null || donor.getName().isBlank() ? "donor" : donor.getName().trim();
        String confirmation = payment.getStatus() == PaymentStatus.SUCCESS
                ? "PayHere confirmed this card payment. It is recorded as received."
                : "An officer confirms the payment before it is treated as received.";
        return """
                Hello %s,

                This is your DRRAS donation receipt.

                Donation: %s
                Amount: %s %s
                Method: %s
                Reference: %s
                Status: %s

                %s
                The full card number and security code are not stored and are not included in this email.

                DRRAS — Disaster Response & Resource Allocation System
                """.formatted(
                name,
                payment.getDonation().getId() == null ? "" : payment.getDonation().getId(),
                amount(payment),
                payment.getCurrency(),
                method(payment),
                payment.getTransactionReference(),
                payment.getDonation().getStatus(),
                confirmation);
    }

    private static String amount(DonationPayment payment) {
        return BigDecimal.valueOf(payment.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String method(DonationPayment payment) {
        if (payment.getPaymentMethod() == PaymentMethod.CASH) {
            return "Cash";
        }
        String brand = CardBrand.parse(payment.getCardBrand())
                .map(CardBrand::displayName)
                .orElse(payment.getCardBrand());
        if (brand == null || brand.isBlank()) {
            brand = "Card";
        }
        if (payment.getCardLast4() == null || payment.getCardLast4().isBlank()) {
            return brand;
        }
        return brand + " ending " + payment.getCardLast4();
    }
}
