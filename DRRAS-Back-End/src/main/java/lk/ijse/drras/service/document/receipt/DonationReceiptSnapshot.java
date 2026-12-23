package lk.ijse.drras.service.document.receipt;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.enums.donation.CardBrand;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.exception.CustomException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Values copied from stored donation, donor, and payment rows. Missing facts are rejected.
 */
public record DonationReceiptSnapshot(
        String receiptNumber,
        String donationReference,
        String donorName,
        String donorEmail,
        String donorPhone,
        String amount,
        String currency,
        String donationDate,
        String paymentMethod,
        String transactionReference,
        String paymentStatus) {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);

    public static DonationReceiptSnapshot from(Donation donation, DonationPayment payment) {
        if (donation == null || donation.getId() == null) {
            throw new CustomException("Donation not found");
        }
        if (donation.getType() != DonationType.MONEY) {
            throw new CustomException("A donation receipt is issued for a monetary donation");
        }
        if (donation.getStatus() != DonationStatus.VERIFIED) {
            throw new CustomException("A confirmed receipt is available after the payment is verified");
        }
        if (payment == null || payment.getId() == null) {
            throw new CustomException("A monetary donation needs a received payment before a receipt can be issued");
        }
        if (payment.getStatus() == null || !payment.getStatus().countsAsReceivedFunds()) {
            throw new CustomException("A confirmed receipt is available after the payment is verified");
        }
        Donor donor = donation.getDonor();
        if (donor == null || blank(donor.getName()) || blank(donor.getEmail())) {
            throw new CustomException("Donor information is incomplete");
        }
        if (payment.getAmount() == null || payment.getAmount() <= 0 || payment.getCurrency() == null) {
            throw new CustomException("Payment information is incomplete");
        }
        if (payment.getPaymentMethod() == null || blank(payment.getTransactionReference())) {
            throw new CustomException("Payment information is incomplete");
        }
        LocalDateTime paidAt = payment.getUpdatedAt() != null ? payment.getUpdatedAt() : payment.getCreatedAt();
        if (paidAt == null) {
            paidAt = donation.getUpdatedAt() != null ? donation.getUpdatedAt() : donation.getCreatedAt();
        }
        if (paidAt == null) {
            throw new CustomException("Payment information is incomplete");
        }
        return new DonationReceiptSnapshot(
                receiptNumber(payment.getId()),
                donation.getId().toString(),
                donor.getName().trim(),
                donor.getEmail().trim(),
                blank(donor.getPhone()) ? "" : donor.getPhone().trim(),
                BigDecimal.valueOf(payment.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString(),
                payment.getCurrency().name(),
                DATE.format(paidAt),
                method(payment),
                transactionReference(payment),
                DonationReceiptCopy.english().confirmedStatus());
    }

    public static String receiptNumber(UUID paymentId) {
        if (paymentId == null) {
            throw new CustomException("Payment information is incomplete");
        }
        return "DRRAS-RCP-" + paymentId.toString().replace("-", "").toUpperCase(Locale.ROOT);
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
        if (blank(payment.getCardLast4())) {
            return brand;
        }
        return brand + " ending " + payment.getCardLast4().trim();
    }

    private static String transactionReference(DonationPayment payment) {
        if (!blank(payment.getGatewayPaymentId())) {
            return payment.getGatewayPaymentId().trim();
        }
        return payment.getTransactionReference().trim();
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
