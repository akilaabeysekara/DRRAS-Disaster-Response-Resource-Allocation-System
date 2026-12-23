package lk.ijse.drras.service.mail;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.ReceiptEmailStatus;
import lk.ijse.drras.service.document.GeneratedDocument;
import lk.ijse.drras.service.donation.DonationReceiptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Emails a donation receipt. The message carries the brand and last four digits only.
 * A confirmed receipt includes the generated PDF. A pending recorded payment does not.
 */
@Component
@Slf4j
public class DonationReceiptMailer {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final EmailService emailService;
    private final DonationReceiptService donationReceiptService;
    private final String frontendBaseUrl;

    public DonationReceiptMailer(
            EmailService emailService,
            DonationReceiptService donationReceiptService,
            @Value("${app.frontend.url:http://localhost:5173}") String frontendBaseUrl) {
        this.emailService = emailService;
        this.donationReceiptService = donationReceiptService;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    /**
     * @return the address the receipt was sent to, or null when it was not sent
     */
    public String send(DonationPayment payment) {
        ReceiptEmailStatus outcome = deliver(payment);
        if (outcome != ReceiptEmailStatus.SENT) {
            return null;
        }
        return recipient(payment);
    }

    /**
     * Sends the professional receipt for a monetary payment that is already received and verified.
     */
    public ReceiptEmailStatus deliverVerifiedReceipt(DonationPayment payment) {
        if (!confirmedReceipt(payment)) {
            log.info("Donation receipt email was not sent because the payment is not verified");
            return ReceiptEmailStatus.SKIPPED;
        }
        return deliver(payment);
    }

    ReceiptEmailStatus deliver(DonationPayment payment) {
        String to = recipient(payment);
        if (to.isBlank()) {
            log.info("Donation receipt email was not sent because the donor email is unavailable");
            return ReceiptEmailStatus.SKIPPED;
        }
        if (!validEmail(to)) {
            log.info("Donation receipt email was not sent because the donor email is invalid");
            return ReceiptEmailStatus.SKIPPED;
        }
        if (!emailService.isConfigured()) {
            log.info("Donation receipt email was not sent because mail is not configured");
            return ReceiptEmailStatus.FAILED;
        }
        EmailMessage message;
        try {
            message = confirmedReceipt(payment)
                    ? verifiedReceipt(to, payment)
                    : recordedReceipt(to, payment);
        } catch (RuntimeException exception) {
            log.warn("Donation receipt PDF was not attached ({})", exception.getClass().getSimpleName());
            return ReceiptEmailStatus.FAILED;
        }
        boolean sent = emailService.send(message);
        if (!sent) {
            log.warn("Donation receipt email failed");
            return ReceiptEmailStatus.FAILED;
        }
        return ReceiptEmailStatus.SENT;
    }

    static boolean validEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        return !trimmed.isEmpty()
                && trimmed.indexOf('\r') < 0
                && trimmed.indexOf('\n') < 0
                && EMAIL.matcher(trimmed).matches();
    }

    private EmailMessage verifiedReceipt(String to, DonationPayment payment) {
        EmailMessage message = DonationReceiptEmailComposer.compose(to, payment, frontendBaseUrl);
        GeneratedDocument receipt = donationReceiptService.generateConfirmed(payment);
        if (receipt == null || receipt.content().length < 5) {
            throw new IllegalStateException("Donation receipt PDF was empty");
        }
        return message.withAttachment(new EmailAttachment(
                receipt.filename(),
                receipt.contentType(),
                receipt.content()));
    }

    static boolean confirmedReceipt(DonationPayment payment) {
        Donation donation = payment == null ? null : payment.getDonation();
        return payment != null
                && payment.getStatus() != null
                && payment.getStatus().countsAsReceivedFunds()
                && donation != null
                && donation.getType() == DonationType.MONEY
                && donation.getStatus() == DonationStatus.VERIFIED;
    }

    private static String recipient(DonationPayment payment) {
        Donor donor = payment == null || payment.getDonation() == null ? null : payment.getDonation().getDonor();
        return donor == null || donor.getEmail() == null ? "" : donor.getEmail().trim();
    }

    private static EmailMessage recordedReceipt(String to, DonationPayment payment) {
        Donor donor = payment.getDonation() == null ? null : payment.getDonation().getDonor();
        return new EmailMessage(
                to,
                "DRRAS donation receipt " + payment.getTransactionReference(),
                recordedText(donor, payment),
                recordedHtml(donor, payment));
    }

    private static String recordedText(Donor donor, DonationPayment payment) {
        RecordedDetails details = RecordedDetails.from(donor, payment);
        return """
                DRRAS - Disaster Response & Resource Allocation System

                Hello %s,

                This DRRAS donation payment has been recorded and is awaiting verification.
                It is not yet treated as received.

                Donation: %s
                Amount: %s %s
                Method: %s
                Reference: %s
                Payment status: %s
                Donation status: %s

                An officer must verify this payment before DRRAS treats it as received.
                A confirmed receipt with the official PDF is sent after verification.

                The full card number and security code are not stored and are not included in this email.

                DRRAS - Disaster Response & Resource Allocation System
                """.formatted(
                details.donorName(),
                details.donationId(),
                details.amountValue(),
                details.currency(),
                details.method(),
                details.reference(),
                details.paymentStatus(),
                details.donationStatus());
    }

    private static String recordedHtml(Donor donor, DonationPayment payment) {
        RecordedDetails details = RecordedDetails.from(donor, payment);
        String body = """
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:#334155;">Hello %s,</p>
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:#334155;">This DRRAS donation payment has been recorded and is awaiting verification. It is not yet treated as received.</p>
                <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="margin:0 0 20px;border:1px solid #e2e8f0;border-radius:12px;">
                  %s
                  %s
                  %s
                  %s
                  %s
                  %s
                </table>
                <p style="margin:0 0 12px;font-size:14px;line-height:1.6;color:#334155;">An officer must verify this payment before DRRAS treats it as received. A confirmed receipt with the official PDF is sent after verification.</p>
                <p style="margin:0;font-size:13px;line-height:1.6;color:#64748b;">The full card number and security code are not stored and are not included in this email.</p>
                """.formatted(
                TransactionalEmailHtml.escape(details.donorName()),
                recordedRow("Donation", details.donationId()),
                recordedRow("Amount", details.amountValue() + " " + details.currency()),
                recordedRow("Method", details.method()),
                recordedRow("Reference", details.reference()),
                recordedRow("Payment status", details.paymentStatus()),
                recordedRow("Donation status", details.donationStatus()));
        return TransactionalEmailHtml.document(
                "This donation payment is recorded and awaiting verification.",
                "Donation payment awaiting verification",
                body);
    }

    private static String recordedRow(String label, String value) {
        return """
                <tr>
                  <td style="padding:10px 14px;border-bottom:1px solid #e2e8f0;font-size:13px;color:#64748b;width:42%%;">%s</td>
                  <td style="padding:10px 14px;border-bottom:1px solid #e2e8f0;font-size:14px;color:#0f172a;font-weight:600;">%s</td>
                </tr>
                """.formatted(TransactionalEmailHtml.escape(label), TransactionalEmailHtml.escape(value));
    }

    private record RecordedDetails(
            String donorName,
            String donationId,
            String amountValue,
            String currency,
            String method,
            String reference,
            String paymentStatus,
            String donationStatus) {

        static RecordedDetails from(Donor donor, DonationPayment payment) {
            String name = donor == null || donor.getName() == null || donor.getName().isBlank()
                    ? "donor"
                    : donor.getName().trim();
            String donationId = payment.getDonation() == null || payment.getDonation().getId() == null
                    ? ""
                    : payment.getDonation().getId().toString();
            String donationStatus = payment.getDonation() == null || payment.getDonation().getStatus() == null
                    ? "PENDING"
                    : payment.getDonation().getStatus().name();
            String paymentStatus = payment.getStatus() == null ? "RECORDED" : payment.getStatus().name();
            String currency = payment.getCurrency() == null ? "" : payment.getCurrency().name();
            return new RecordedDetails(
                    name,
                    donationId,
                    amount(payment),
                    currency,
                    DonationReceiptEmailComposer.paymentMethod(payment),
                    payment.getTransactionReference() == null ? "" : payment.getTransactionReference(),
                    paymentStatus + " / AWAITING VERIFICATION",
                    donationStatus);
        }
    }

    private static String amount(DonationPayment payment) {
        return BigDecimal.valueOf(payment.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
