package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.donation.DonationDTO;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonorRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.service.document.GeneratedDocument;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.service.donation.DonationReceiptService;
import lk.ijse.drras.service.donation.DonationService;
import lk.ijse.drras.service.mail.EmailMessage;
import lk.ijse.drras.service.mail.EmailService;
import lk.ijse.drras.support.MySqlIntegrationTest;
import lk.ijse.drras.support.StaffSessions;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class DonationReceiptIT extends MySqlIntegrationTest {

    @Autowired private DonationService donationService;
    @Autowired private DonationPaymentService donationPaymentService;
    @Autowired private DonationReceiptService donationReceiptService;
    @Autowired private DonorRepository donorRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private JdbcTemplate jdbcTemplate;

    @MockBean private EmailService emailService;

    @BeforeEach
    void mailIsConfigured() {
        when(emailService.isConfigured()).thenReturn(true);
        when(emailService.send(any(EmailMessage.class))).thenReturn(true);
    }

    @AfterEach
    void clearUser() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void verifiedCashDonationIssuesAStableReceiptForTheOwnerAndStaff() throws Exception {
        User owner = publicUser("Receipt Owner " + suffix());
        Donor donor = linkedDonor(owner);
        StaffSessions.signIn(userRepository, "receipt-officer-" + suffix() + "@drras.test", "receipt_officer_" + suffix());
        DonationDTO donation = moneyDonation(donor);
        recordCash(donation.getId(), 1250.0);
        donationService.verifyDonation(UUID.fromString(donation.getId()));

        signIn(owner);
        GeneratedDocument first = donationReceiptService.download(UUID.fromString(donation.getId()));
        GeneratedDocument second = donationReceiptService.download(UUID.fromString(donation.getId()));

        assertThat(first.filename()).isEqualTo("DRRAS-Donation-Receipt.pdf");
        try (PDDocument pdf = Loader.loadPDF(first.content());
             PDDocument again = Loader.loadPDF(second.content())) {
            String text = new PDFTextStripper().getText(pdf);
            String repeated = new PDFTextStripper().getText(again);
            assertThat(text).contains("Receipt Owner").contains("1250.00").contains("LKR").contains("Cash");
            assertThat(receiptNumber(text)).isEqualTo(receiptNumber(repeated));
        }

        StaffSessions.signIn(userRepository, "receipt-officer-" + suffix() + "@drras.test", "receipt_officer_" + suffix());
        assertThat(donationReceiptService.download(UUID.fromString(donation.getId())).content()).isNotEmpty();
        assertThat(donationService.getDonationById(UUID.fromString(donation.getId())).getStatus())
                .isEqualTo(DonationStatus.VERIFIED);
    }

    @Test
    void anotherDonorCannotDownloadTheReceipt() {
        User owner = publicUser("Owner " + suffix());
        User stranger = publicUser("Stranger " + suffix());
        Donor donor = linkedDonor(owner);
        StaffSessions.signIn(userRepository, "receipt-officer-" + suffix() + "@drras.test", "receipt_officer_" + suffix());
        DonationDTO donation = moneyDonation(donor);
        recordCash(donation.getId(), 900.0);
        donationService.verifyDonation(UUID.fromString(donation.getId()));

        signIn(stranger);
        assertThatThrownBy(() -> donationReceiptService.download(UUID.fromString(donation.getId())))
                .isInstanceOf(CustomException.class)
                .hasMessage("Donation not found");
    }

    @Test
    void pendingDonationDoesNotIssueAReceipt() {
        User owner = publicUser("Pending " + suffix());
        Donor donor = linkedDonor(owner);
        StaffSessions.signIn(userRepository, "receipt-officer-" + suffix() + "@drras.test", "receipt_officer_" + suffix());
        DonationDTO donation = moneyDonation(donor);
        recordCash(donation.getId(), 700.0);

        signIn(owner);
        assertThatThrownBy(() -> donationReceiptService.download(UUID.fromString(donation.getId())))
                .isInstanceOf(CustomException.class)
                .hasMessage("A confirmed receipt is available after the payment is verified");
    }

    @Test
    void missingDonorInformationDoesNotIssueAReceipt() {
        User owner = publicUser("Missing " + suffix());
        Donor donor = linkedDonor(owner);
        StaffSessions.signIn(userRepository, "receipt-officer-" + suffix() + "@drras.test", "receipt_officer_" + suffix());
        DonationDTO donation = moneyDonation(donor);
        recordCash(donation.getId(), 650.0);
        donationService.verifyDonation(UUID.fromString(donation.getId()));
        jdbcTemplate.update("UPDATE donor SET name = ' ' WHERE email = ?", donor.getEmail());

        signIn(owner);
        assertThatThrownBy(() -> donationReceiptService.download(UUID.fromString(donation.getId())))
                .isInstanceOf(CustomException.class)
                .hasMessage("Donor information is incomplete");
    }

    private DonationDTO moneyDonation(Donor donor) {
        DonationDTO donation = new DonationDTO();
        donation.setDonorId(donor.getId().toString());
        donation.setType(DonationType.MONEY);
        return donationService.createDonation(donation);
    }

    private void recordCash(String donationId, double amount) {
        DonationPaymentDTO payment = new DonationPaymentDTO();
        payment.setDonationId(donationId);
        payment.setAmount(amount);
        payment.setCurrency(CurrencyType.LKR);
        payment.setPaymentMethod(PaymentMethod.CASH);
        payment.setTransactionReference("CASH-" + suffix());
        donationPaymentService.createPayment(payment);
    }

    private User publicUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username.replace(' ', '.') + "@drras.test");
        user.setPassword("hash");
        user.setPhone("0771234567");
        user.setRole(UserRole.PUBLIC);
        user.setActive(true);
        return userRepository.saveAndFlush(user);
    }

    private Donor linkedDonor(User user) {
        Donor donor = new Donor();
        donor.setName(user.getUsername());
        donor.setEmail(user.getEmail());
        donor.setPhone(user.getPhone());
        donor.setUser(user);
        return donorRepository.saveAndFlush(donor);
    }

    private static void signIn(User user) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))));
    }

    private static String receiptNumber(String text) {
        int start = text.indexOf("DRRAS-RCP-");
        assertThat(start).isGreaterThanOrEqualTo(0);
        return text.substring(start, start + 42).replaceAll("\\s+", "");
    }

    private static String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
