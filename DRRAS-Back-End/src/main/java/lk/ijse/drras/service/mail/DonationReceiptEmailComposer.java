package lk.ijse.drras.service.mail;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.enums.donation.CardBrand;
import lk.ijse.drras.enums.donation.PaymentMethod;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Professional receipt for a PayHere payment that DRRAS has already verified.
 * Values come from the stored payment. Card numbers, expiry dates, and secrets are omitted.
 */
public final class DonationReceiptEmailComposer {

    public static final String SUBJECT = "DRRAS - Donation Payment Receipt";

    private static final DateTimeFormatter PAID_AT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);
    private static final String THANK_YOU =
            "Thank you for supporting the Disaster Response & Resource Allocation System (DRRAS). "
                    + "Your donation has been successfully received and verified. "
                    + "Your contribution helps support disaster-affected communities across Sri Lanka.";
    private static final String RELIEF =
            "This contribution supports disaster response and relief activities in Sri Lanka.";

    private DonationReceiptEmailComposer() {
    }

    public static EmailMessage compose(String to, DonationPayment payment, String frontendBaseUrl) {
        ReceiptDetails details = ReceiptDetails.from(payment, frontendBaseUrl);
        return new EmailMessage(to, SUBJECT, text(details), html(details));
    }

    private static String text(ReceiptDetails details) {
        return """
                DRRAS - Disaster Response & Resource Allocation System

                %s

                Donor: %s
                Amount: %s
                Currency: %s
                Payment method: %s
                %s: %s
                DRRAS donation reference: %s
                Payment date and time: %s
                Payment status: SUCCESSFUL / VERIFIED

                %s

                DRRAS website: %s
                Contact and support: %s
                DRRAS has no support inbox. For an emergency, call 117 (Disaster Management Centre).

                The full card number, security code, and expiry date are not stored and are not included in this email.

                © %s DRRAS - Disaster Response & Resource Allocation System
                """.formatted(
                THANK_YOU,
                details.donorName(),
                details.amount(),
                details.currency(),
                details.method(),
                details.referenceLabel(),
                details.paymentReference(),
                details.donationReference(),
                details.paidAt(),
                RELIEF,
                details.website(),
                details.contact(),
                details.year());
    }

    private static String html(ReceiptDetails details) {
        String body = """
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:#334155;">%s</p>
                <p style="margin:0 0 20px;font-size:15px;line-height:1.6;color:#334155;">Hello %s,</p>
                <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="margin:0 0 20px;border:1px solid #e2e8f0;border-radius:12px;">
                  %s
                  %s
                  %s
                  %s
                  %s
                  %s
                  %s
                  %s
                </table>
                <p style="margin:0 0 16px;font-size:14px;line-height:1.6;color:#334155;">%s</p>
                <p style="margin:0 0 12px;font-size:14px;line-height:1.6;color:#334155;">DRRAS website: <a href="%s" style="color:#1d4ed8;">%s</a></p>
                <p style="margin:0 0 12px;font-size:14px;line-height:1.6;color:#334155;">Contact and support: <a href="%s" style="color:#1d4ed8;">%s</a>. DRRAS has no support inbox. For an emergency, call 117 (Disaster Management Centre).</p>
                <p style="margin:0;font-size:13px;line-height:1.6;color:#64748b;">The full card number, security code, and expiry date are not stored and are not included in this email.</p>
                <p style="margin:16px 0 0;font-size:12px;line-height:1.5;color:#64748b;">© %s DRRAS - Disaster Response &amp; Resource Allocation System</p>
                """.formatted(
                TransactionalEmailHtml.escape(THANK_YOU),
                TransactionalEmailHtml.escape(details.donorName()),
                row("Donor", details.donorName()),
                row("Amount", details.amount()),
                row("Currency", details.currency()),
                row("Payment method", details.method()),
                row(details.referenceLabel(), details.paymentReference()),
                row("DRRAS donation reference", details.donationReference()),
                row("Payment date and time", details.paidAt()),
                row("Payment status", "SUCCESSFUL / VERIFIED"),
                TransactionalEmailHtml.escape(RELIEF),
                TransactionalEmailHtml.escape(details.website()),
                TransactionalEmailHtml.escape(details.website()),
                TransactionalEmailHtml.escape(details.contact()),
                TransactionalEmailHtml.escape(details.contact()),
                TransactionalEmailHtml.escape(details.year()));
        return TransactionalEmailHtml.document(
                "Your DRRAS donation has been successfully received and verified.",
                "Donation payment receipt",
                body);
    }

    private static String row(String label, String value) {
        return """
                <tr>
                  <td style="padding:10px 14px;border-bottom:1px solid #e2e8f0;font-size:13px;color:#64748b;width:42%%;">%s</td>
                  <td style="padding:10px 14px;border-bottom:1px solid #e2e8f0;font-size:14px;color:#0f172a;font-weight:600;">%s</td>
                </tr>
                """.formatted(TransactionalEmailHtml.escape(label), TransactionalEmailHtml.escape(value));
    }

    static String paymentMethod(DonationPayment payment) {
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

    static String paymentAmount(DonationPayment payment) {
        return BigDecimal.valueOf(payment.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private record ReceiptDetails(
            String donorName,
            String amount,
            String currency,
            String method,
            String referenceLabel,
            String paymentReference,
            String donationReference,
            String paidAt,
            String website,
            String contact,
            String year) {

        static ReceiptDetails from(DonationPayment payment, String frontendBaseUrl) {
            Donation donation = payment.getDonation();
            Donor donor = donation == null ? null : donation.getDonor();
            String donorName = donor == null || donor.getName() == null || donor.getName().isBlank()
                    ? "donor"
                    : donor.getName().trim();
            String website = normalizeBase(frontendBaseUrl);
            String contact = website.isEmpty() ? "https://drras.akilaabeysekara.com/contact" : website + "/contact";
            boolean payHere = payment.getGatewayPaymentId() != null && !payment.getGatewayPaymentId().isBlank();
            String paymentReference = firstPresent(payment.getGatewayPaymentId(), payment.getTransactionReference());
            String donationReference = donation == null || donation.getId() == null
                    ? payment.getTransactionReference()
                    : donation.getId().toString();
            LocalDateTime paidAt = payment.getUpdatedAt() != null ? payment.getUpdatedAt() : payment.getCreatedAt();
            String paidAtText = paidAt == null ? "Recorded by DRRAS" : PAID_AT.format(paidAt);
            String year = String.valueOf(paidAt == null ? LocalDateTime.now().getYear() : paidAt.getYear());
            return new ReceiptDetails(
                    donorName,
                    paymentAmount(payment),
                    payment.getCurrency() == null ? "" : payment.getCurrency().name(),
                    paymentMethod(payment),
                    payHere ? "PayHere payment reference" : "Payment transaction reference",
                    paymentReference == null ? "" : paymentReference,
                    donationReference == null ? "" : donationReference,
                    paidAtText,
                    website.isEmpty() ? "https://drras.akilaabeysekara.com" : website,
                    contact,
                    year);
        }

        private static String firstPresent(String primary, String fallback) {
            if (primary != null && !primary.isBlank()) {
                return primary.trim();
            }
            return fallback == null ? "" : fallback.trim();
        }

        private static String normalizeBase(String frontendBaseUrl) {
            String base = frontendBaseUrl == null ? "" : frontendBaseUrl.trim();
            while (base.endsWith("/")) {
                base = base.substring(0, base.length() - 1);
            }
            return base;
        }
    }
}
