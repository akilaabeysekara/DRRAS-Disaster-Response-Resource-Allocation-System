package lk.ijse.drras.service.impl;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import lk.ijse.drras.dto.donation.DonationDTO;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.dto.donation.PayHereCheckoutRequest;
import lk.ijse.drras.dto.donation.PayHereCheckoutResponse;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.enums.donation.ReceiptEmailStatus;
import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lk.ijse.drras.repository.donation.DonationRepository;
import lk.ijse.drras.repository.donation.DonorRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.service.donation.DonationService;
import lk.ijse.drras.support.MimeAttachments;
import lk.ijse.drras.support.MySqlIntegrationTest;
import lk.ijse.drras.support.StaffSessions;
import lk.ijse.drras.util.PayHereSignatures;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

/**
 * Exercises payment confirmation through the real SmtpEmailService and inspects
 * the MIME message that would be handed to SMTP. This does not contact Brevo.
 */
@TestPropertySource(properties = {
        "spring.mail.host=smtp.drras.test",
        "drras.mail.from=no-reply@drras.test",
        "spring.jpa.open-in-view=false",
        "drras.payhere.sandbox=true",
        "drras.payhere.live-enabled=false",
        "drras.payhere.merchant-id=1211149",
        "drras.payhere.merchant-secret=payhere-test-secret",
        "drras.payhere.checkout-url=https://sandbox.payhere.lk/pay/checkout",
        "drras.payhere.notify-url=https://akilaabeysekara.com/api/v1/donation-payments/payhere/notify",
        "drras.payhere.return-url=https://akilaabeysekara.com/donations/payment/return",
        "drras.payhere.cancel-url=https://akilaabeysekara.com/donations/payment/cancel",
        "drras.cors.allowed-origins=https://drras.akilaabeysekara.com"
})
class DonationReceiptMailIT extends MySqlIntegrationTest {

    private static final String MERCHANT_ID = "1211149";
    private static final String SECRET = "payhere-test-secret";

    @Autowired private DonationPaymentService donationPaymentService;
    @Autowired private DonationService donationService;
    @Autowired private DonationPaymentRepository paymentRepository;
    @Autowired private DonationRepository donationRepository;
    @Autowired private DonorRepository donorRepository;
    @Autowired private UserRepository userRepository;

    @MockBean private JavaMailSender mailSender;

    private final List<MimeMessage> sent = new ArrayList<>();

    @BeforeEach
    void captureMime() throws Exception {
        sent.clear();
        when(mailSender.createMimeMessage()).thenAnswer(invocation -> new MimeMessage((Session) null));
        doAnswer(invocation -> {
            MimeMessage mime = invocation.getArgument(0);
            mime.saveChanges();
            sent.add(mime);
            return null;
        }).when(mailSender).send(any(MimeMessage.class));
    }

    @AfterEach
    void clearUser() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void successfulPayHereNotificationAttachesAReadablePdfReceipt() throws Exception {
        User donor = publicDonor("Mime Donor " + suffix());
        signIn(donor);
        PayHereCheckoutResponse checkout = donationPaymentService.startCardCheckout(request(1500));

        donationPaymentService.applyPayHereNotification(notice(checkout, "2", "1500.00"));

        DonationPayment payment = paymentRepository.findByTransactionReference(checkout.getOrderId()).orElseThrow();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payment.getDonation().getStatus()).isEqualTo(DonationStatus.VERIFIED);
        assertThat(payment.getReceiptEmailStatus()).isEqualTo(ReceiptEmailStatus.SENT);
        assertThat(sent).hasSize(1);
        assertThat(sent.get(0).getSubject()).isEqualTo("DRRAS - Donation Payment Receipt");
        assertThat(MimeAttachments.html(sent.get(0)))
                .contains("https://drras.akilaabeysekara.com/images/drras-logo.png")
                .contains("align=\"right\"")
                .contains("Donation payment receipt")
                .doesNotContain("cid:drras-logo");
        MimeAttachments.requireHostedLogo(sent.get(0));
        byte[] pdf = MimeAttachments.requirePdf(sent.get(0), "DRRAS-Donation-Receipt.pdf");
        String text = MimeAttachments.pdfText(pdf);
        assertThat(text)
                .contains("Mime Donor")
                .contains("1500.00")
                .contains("LKR")
                .contains("CONFIRMED / VERIFIED")
                .contains(payment.getDonation().getId().toString());
        assertThat(MimeAttachments.pdfHasImage(pdf)).isTrue();
    }

    @Test
    void officerVerifiedCashDonationSendsAConfirmedPdfReceipt() throws Exception {
        User owner = publicDonor("Cash Mime " + suffix());
        Donor donor = linkedDonor(owner);
        StaffSessions.signIn(userRepository, "mime-officer-" + suffix() + "@drras.test", "mime_officer_" + suffix());
        DonationDTO donation = new DonationDTO();
        donation.setDonorId(donor.getId().toString());
        donation.setType(DonationType.MONEY);
        donation = donationService.createDonation(donation);

        DonationPaymentDTO payment = new DonationPaymentDTO();
        payment.setDonationId(donation.getId());
        payment.setAmount(800.0);
        payment.setCurrency(CurrencyType.LKR);
        payment.setPaymentMethod(PaymentMethod.CASH);
        payment.setTransactionReference("CASH-" + suffix());
        donationPaymentService.createPayment(payment);

        assertThat(sent).hasSize(1);
        assertThat(sent.get(0).getSubject()).startsWith("DRRAS donation receipt");
        assertThat(MimeAttachments.html(sent.get(0)))
                .contains("https://drras.akilaabeysekara.com/images/drras-logo.png")
                .contains("align=\"right\"")
                .contains("Donation payment awaiting verification")
                .contains("AWAITING VERIFICATION")
                .doesNotContain("SUCCESSFUL / VERIFIED");
        MimeAttachments.requireHostedLogo(sent.get(0));
        assertThat(sent.get(0).getContentType()).contains("multipart");

        donationService.verifyDonation(UUID.fromString(donation.getId()));

        DonationPayment stored = paymentRepository.findByTransactionReference(payment.getTransactionReference()).orElseThrow();
        assertThat(donationRepository.findById(UUID.fromString(donation.getId())).orElseThrow().getStatus())
                .isEqualTo(DonationStatus.VERIFIED);
        assertThat(stored.getReceiptEmailStatus()).isEqualTo(ReceiptEmailStatus.SENT);
        assertThat(sent).hasSize(2);
        assertThat(MimeAttachments.html(sent.get(1)))
                .contains("https://drras.akilaabeysekara.com/images/drras-logo.png")
                .contains("align=\"right\"");
        MimeAttachments.requireHostedLogo(sent.get(1));
        byte[] pdf = MimeAttachments.requirePdf(sent.get(1), "DRRAS-Donation-Receipt.pdf");
        assertThat(MimeAttachments.pdfText(pdf)).contains("Cash Mime").contains("800.00").contains("Cash");
        assertThat(MimeAttachments.pdfHasImage(pdf)).isTrue();
    }

    @Test
    void pendingFailedAndCancelledPaymentsDoNotSendAConfirmedPdf() {
        User donor = publicDonor("Pending Mime " + suffix());
        signIn(donor);
        PayHereCheckoutResponse pending = donationPaymentService.startCardCheckout(request(1500));
        donationPaymentService.applyPayHereNotification(notice(pending, "0", "1500.00"));

        PayHereCheckoutResponse failed = donationPaymentService.startCardCheckout(request(1500));
        donationPaymentService.applyPayHereNotification(notice(failed, "-2", "1500.00"));

        PayHereCheckoutResponse cancelled = donationPaymentService.startCardCheckout(request(1500));
        donationPaymentService.applyPayHereNotification(notice(cancelled, "-1", "1500.00"));

        assertThat(sent).isEmpty();
    }

    private PayHereCheckoutRequest request(double amount) {
        PayHereCheckoutRequest request = new PayHereCheckoutRequest();
        request.setAmount(amount);
        request.setCurrency(CurrencyType.LKR);
        request.setAddress("12 Temple Road");
        request.setCity("Colombo");
        request.setCountry("Sri Lanka");
        return request;
    }

    private Map<String, String> notice(PayHereCheckoutResponse checkout, String statusCode, String amount) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("merchant_id", MERCHANT_ID);
        form.put("order_id", checkout.getOrderId());
        form.put("payment_id", "PH" + checkout.getOrderId().substring(5, 17));
        form.put("payhere_amount", amount);
        form.put("payhere_currency", "LKR");
        form.put("status_code", statusCode);
        form.put("md5sig", PayHereSignatures.notificationHash(
                MERCHANT_ID, checkout.getOrderId(), amount, "LKR", statusCode, SECRET));
        form.put("method", "VISA");
        form.put("card_no", "************4242");
        form.put("custom_1", checkout.getDonationId());
        form.put("custom_2", checkout.getPaymentId());
        return form;
    }

    private User publicDonor(String username) {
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

    private static String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
