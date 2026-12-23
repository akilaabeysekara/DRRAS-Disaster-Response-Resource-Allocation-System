package lk.ijse.drras.service.donation;

import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lk.ijse.drras.repository.donation.DonationRepository;
import lk.ijse.drras.service.document.DocumentGenerationService;
import lk.ijse.drras.service.document.GeneratedDocument;
import lk.ijse.drras.service.user.ActingUser;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DonationReceiptServiceTest {

    private final DonationRepository donationRepository = mock(DonationRepository.class);
    private final DonationPaymentRepository paymentRepository = mock(DonationPaymentRepository.class);
    private final ActingUser actingUser = mock(ActingUser.class);
    private final DonationReceiptService receipts = new DonationReceiptService(
            donationRepository,
            paymentRepository,
            new DocumentGenerationService(),
            actingUser);

    @Test
    void ownerDownloadsAConfirmedReceipt() {
        User owner = user(UserRole.PUBLIC);
        Donation donation = verifiedDonation(owner);
        DonationPayment payment = confirmedPayment(donation);
        when(actingUser.require()).thenReturn(owner);
        when(donationRepository.findByIdWithDonor(donation.getId())).thenReturn(Optional.of(donation));
        when(paymentRepository.findByDonation_Id(donation.getId())).thenReturn(List.of(payment));

        GeneratedDocument document = receipts.download(donation.getId());

        assertThat(document.filename()).isEqualTo("DRRAS-Donation-Receipt.pdf");
        assertThat(new String(document.content(), 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void anotherDonorCannotDownloadTheReceipt() {
        User owner = user(UserRole.PUBLIC);
        User stranger = user(UserRole.PUBLIC);
        Donation donation = verifiedDonation(owner);
        when(actingUser.require()).thenReturn(stranger);
        when(donationRepository.findByIdWithDonor(donation.getId())).thenReturn(Optional.of(donation));

        assertThatThrownBy(() -> receipts.download(donation.getId()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Donation not found");
    }

    @Test
    void staffCanDownloadAConfirmedReceipt() {
        User owner = user(UserRole.PUBLIC);
        User officer = user(UserRole.OFFICER);
        Donation donation = verifiedDonation(owner);
        DonationPayment payment = confirmedPayment(donation);
        when(actingUser.require()).thenReturn(officer);
        when(donationRepository.findByIdWithDonor(donation.getId())).thenReturn(Optional.of(donation));
        when(paymentRepository.findByDonation_Id(donation.getId())).thenReturn(List.of(payment));

        assertThat(receipts.download(donation.getId()).content()).isNotEmpty();
    }

    @Test
    void pendingDonationDoesNotIssueAReceipt() {
        User owner = user(UserRole.PUBLIC);
        Donation donation = verifiedDonation(owner);
        donation.setStatus(DonationStatus.PENDING);
        when(actingUser.require()).thenReturn(owner);
        when(donationRepository.findByIdWithDonor(donation.getId())).thenReturn(Optional.of(donation));

        assertThatThrownBy(() -> receipts.download(donation.getId()))
                .isInstanceOf(CustomException.class)
                .hasMessage("A confirmed receipt is available after the payment is verified");
    }

    @Test
    void missingDonorInformationIsRejected() {
        User owner = user(UserRole.PUBLIC);
        Donation donation = verifiedDonation(owner);
        donation.getDonor().setEmail(" ");
        DonationPayment payment = confirmedPayment(donation);
        when(actingUser.require()).thenReturn(owner);
        when(donationRepository.findByIdWithDonor(donation.getId())).thenReturn(Optional.of(donation));
        when(paymentRepository.findByDonation_Id(donation.getId())).thenReturn(List.of(payment));

        assertThatThrownBy(() -> receipts.download(donation.getId()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Donor information is incomplete");
    }

    private static User user(UserRole role) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setRole(role);
        user.setEmail(role.name().toLowerCase() + "@drras.dev");
        return user;
    }

    private static Donation verifiedDonation(User owner) {
        Donor donor = new Donor();
        donor.setName("Akila Donor");
        donor.setEmail("donor.akila@drras.dev");
        donor.setPhone("0771234567");
        donor.setUser(owner);
        Donation donation = new Donation();
        donation.setId(UUID.fromString("11111111-1111-4111-8111-111111111111"));
        donation.setType(DonationType.MONEY);
        donation.setStatus(DonationStatus.VERIFIED);
        donation.setDonor(donor);
        donation.setCreatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        donation.setUpdatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        return donation;
    }

    private static DonationPayment confirmedPayment(Donation donation) {
        DonationPayment payment = new DonationPayment();
        payment.setId(UUID.fromString("22222222-2222-4222-8222-222222222222"));
        payment.setDonation(donation);
        payment.setAmount(1500.0);
        payment.setCurrency(CurrencyType.LKR);
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setCardBrand("VISA");
        payment.setCardLast4("4242");
        payment.setTransactionReference("DRRASORDER1");
        payment.setGatewayPaymentId("PH-998877");
        payment.setCreatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        payment.setUpdatedAt(LocalDateTime.of(2026, 12, 22, 10, 15));
        return payment;
    }
}
