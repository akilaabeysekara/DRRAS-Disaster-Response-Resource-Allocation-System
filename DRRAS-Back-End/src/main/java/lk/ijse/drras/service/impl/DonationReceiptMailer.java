package lk.ijse.drras.service.impl;

import lk.ijse.drras.entity.DonationPayment;
import lk.ijse.drras.entity.Donor;
import lk.ijse.drras.enums.CardBrand;
import lk.ijse.drras.enums.PaymentMethod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Emails a donation receipt. The message carries the brand and last four digits only.
 */
@Component
@Slf4j
public class DonationReceiptMailer {

    private final JavaMailSender mailSender;
    private final String host;
    private final String from;

    public DonationReceiptMailer(
            JavaMailSender mailSender,
            @Value("${spring.mail.host:}") String host,
            @Value("${drras.mail.from:}") String from) {
        this.mailSender = mailSender;
        this.host = host;
        this.from = from;
    }

    /**
     * @return the address the receipt was sent to, or null when it was not sent
     */
    public String send(DonationPayment payment) {
        Donor donor = payment.getDonation() == null ? null : payment.getDonation().getDonor();
        String to = donor == null || donor.getEmail() == null ? "" : donor.getEmail().trim();
        String sender = from == null ? "" : from.trim();
        if (to.isBlank() || sender.isBlank() || host == null || host.isBlank()) {
            log.info("Donation receipt email was not sent because mail is not configured");
            return null;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(to);
        message.setSubject("DRRAS donation receipt " + payment.getTransactionReference());
        message.setText(body(donor, payment));
        try {
            mailSender.send(message);
            return to;
        } catch (MailException ex) {
            log.warn("Donation receipt email failed: {}", ex.getMessage());
            return null;
        }
    }

    private static String body(Donor donor, DonationPayment payment) {
        String name = donor.getName() == null || donor.getName().isBlank() ? "donor" : donor.getName().trim();
        return """
                Hello %s,

                This is your DRRAS donation receipt.

                Amount: %s %s
                Method: %s
                Reference: %s
                Status: %s

                An officer confirms the payment before it is treated as received.
                The full card number and security code are not stored and are not included in this email.

                DRRAS — Disaster Response & Resource Allocation System
                """.formatted(
                name,
                payment.getAmount(),
                payment.getCurrency(),
                method(payment),
                payment.getTransactionReference(),
                payment.getDonation().getStatus());
    }

    private static String method(DonationPayment payment) {
        if (payment.getPaymentMethod() == PaymentMethod.CASH) {
            return "Cash";
        }
        String brand = CardBrand.parse(payment.getCardBrand())
                .map(CardBrand::displayName)
                .orElse(payment.getCardBrand());
        return brand + " ending " + payment.getCardLast4();
    }
}
