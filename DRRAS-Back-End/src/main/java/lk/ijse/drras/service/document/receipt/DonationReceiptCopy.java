package lk.ijse.drras.service.document.receipt;

/**
 * English labels for the donation receipt.
 */
public record DonationReceiptCopy(
        String title,
        String receiptNumber,
        String donationReference,
        String donorSection,
        String donorName,
        String donorEmail,
        String donorPhone,
        String paymentSection,
        String amount,
        String currency,
        String donationDate,
        String paymentMethod,
        String transactionReference,
        String paymentStatus,
        String confirmedStatus,
        String thankYou,
        String electronicStatement,
        String footer) {

    public static DonationReceiptCopy english() {
        return new DonationReceiptCopy(
                "Donation Receipt",
                "Receipt number",
                "Donation reference",
                "Donor",
                "Name",
                "Email",
                "Phone",
                "Donation",
                "Amount",
                "Currency",
                "Donation date",
                "Payment method",
                "Payment transaction reference",
                "Payment status",
                "CONFIRMED / VERIFIED",
                "Thank you for supporting disaster response and relief activities in Sri Lanka.",
                "This receipt was generated electronically by DRRAS from the verified donation record. "
                        + "It is valid without a handwritten signature.",
                "DRRAS - Disaster Response & Resource Allocation System");
    }
}
