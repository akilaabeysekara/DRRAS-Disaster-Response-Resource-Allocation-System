package lk.ijse.drras.service.donation;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lk.ijse.drras.repository.donation.DonationRepository;
import lk.ijse.drras.service.document.DocumentGenerationService;
import lk.ijse.drras.service.document.GeneratedDocument;
import lk.ijse.drras.service.document.receipt.DonationReceiptSnapshot;
import lk.ijse.drras.service.user.ActingUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Issues a confirmed donation receipt from stored records. Download checks that the
 * caller owns the donation or is staff.
 */
@Service
@RequiredArgsConstructor
public class DonationReceiptService {

    private final DonationRepository donationRepository;
    private final DonationPaymentRepository paymentRepository;
    private final DocumentGenerationService documentGenerationService;
    private final ActingUser actingUser;

    @Transactional(readOnly = true)
    public GeneratedDocument download(UUID donationId) {
        User actor = actingUser.require();
        Donation donation = donationRepository.findByIdWithDonor(donationId)
                .orElseThrow(() -> new CustomException("Donation not found"));
        if (!authorized(actor, donation.getDonor())) {
            throw new CustomException("Donation not found");
        }
        return generate(donation, confirmedPayment(donation));
    }

    public GeneratedDocument generateConfirmed(DonationPayment payment) {
        if (payment == null || payment.getDonation() == null) {
            throw new CustomException("Donation not found");
        }
        return generate(payment.getDonation(), payment);
    }

    @Transactional(readOnly = true)
    public GeneratedDocument generateConfirmed(UUID paymentId) {
        DonationPayment payment = paymentRepository.findByIdWithDonationAndDonor(paymentId)
                .orElseThrow(() -> new CustomException("Payment not found"));
        return generate(payment.getDonation(), payment);
    }

    private GeneratedDocument generate(Donation donation, DonationPayment payment) {
        DonationReceiptSnapshot snapshot = DonationReceiptSnapshot.from(donation, payment);
        return documentGenerationService.generateDonationReceipt(snapshot);
    }

    private DonationPayment confirmedPayment(Donation donation) {
        if (donation.getType() != DonationType.MONEY) {
            throw new CustomException("A donation receipt is issued for a monetary donation");
        }
        if (donation.getStatus() != DonationStatus.VERIFIED) {
            throw new CustomException("A confirmed receipt is available after the payment is verified");
        }
        List<DonationPayment> payments = paymentRepository.findByDonation_Id(donation.getId());
        return payments.stream()
                .filter(payment -> payment.getStatus() != null && payment.getStatus().countsAsReceivedFunds())
                .max(Comparator.comparing(DonationPayment::getUpdatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(DonationPayment::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow(() -> new CustomException(
                        "A monetary donation needs a received payment before a receipt can be issued"));
    }

    private static boolean authorized(User actor, Donor donor) {
        if (actor.getRole() == UserRole.ADMIN || actor.getRole() == UserRole.OFFICER) {
            return true;
        }
        return donor != null
                && donor.getUser() != null
                && donor.getUser().getId() != null
                && donor.getUser().getId().equals(actor.getId());
    }
}
