package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.donation.DonationDTO;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.dto.donation.PayHereCheckoutRequest;
import lk.ijse.drras.dto.donation.PayHereCheckoutResponse;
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
import lk.ijse.drras.enums.donation.ReceiptEmailStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonationEventRepository;
import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lk.ijse.drras.repository.donation.DonationRepository;
import lk.ijse.drras.repository.donation.DonorRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.service.donation.DonationService;
import lk.ijse.drras.service.mail.EmailMessage;
import lk.ijse.drras.service.mail.EmailService;
import lk.ijse.drras.support.MySqlIntegrationTest;
import lk.ijse.drras.support.StaffSessions;
import lk.ijse.drras.util.PayHereSignatures;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@TestPropertySource(properties = {
        "drras.payhere.sandbox=true",
        "drras.payhere.live-enabled=false",
        "drras.payhere.merchant-id=1211149",
        "drras.payhere.merchant-secret=payhere-test-secret",
        "drras.payhere.checkout-url=https://sandbox.payhere.lk/pay/checkout",
        "drras.payhere.notify-url=https://akilaabeysekara.com/api/v1/donation-payments/payhere/notify",
        "drras.payhere.return-url=https://akilaabeysekara.com/donations/payment/return",
        "drras.payhere.cancel-url=https://akilaabeysekara.com/donations/payment/cancel",
        "drras.cors.allowed-origins=https://drras.akilaabeysekara.com,https://drras-frontend.vercel.app"
})
class PayHerePaymentIT extends MySqlIntegrationTest {

    private static final String MERCHANT_ID = "1211149";
    private static final String SECRET = "payhere-test-secret";

    @Autowired private DonationPaymentService donationPaymentService;
    @Autowired private DonationService donationService;
    @Autowired private DonationPaymentRepository paymentRepository;
    @Autowired private DonationRepository donationRepository;
    @Autowired private DonationEventRepository donationEventRepository;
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
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void rejectsLkrCheckoutBelowFiftyWithoutCreatingAPendingPayment() {
        User donor = publicDonor("Akila " + suffix());
        signIn(donor);
        long paymentsBefore = paymentRepository.count();
        long donationsBefore = donationRepository.count();

        for (double amount : new double[] {10, 20, 49, 49.99}) {
            PayHereCheckoutRequest request = request(amount);
            assertThatThrownBy(() -> donationPaymentService.startCardCheckout(request))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Minimum online donation amount is LKR 50.00.");
        }

        assertThat(paymentRepository.count()).isEqualTo(paymentsBefore);
        assertThat(donationRepository.count()).isEqualTo(donationsBefore);
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void acceptsLkrCheckoutAtFiftyAndOneHundred() {
        User donor = publicDonor("Akila " + suffix());
        signIn(donor);

        PayHereCheckoutResponse fifty = donationPaymentService.startCardCheckout(request(50));
        PayHereCheckoutResponse hundred = donationPaymentService.startCardCheckout(request(100));

        assertThat(fifty.getFields()).containsEntry("amount", "50.00").containsEntry("currency", "LKR");
        assertThat(hundred.getFields()).containsEntry("amount", "100.00").containsEntry("currency", "LKR");
        assertThat(fifty.getPaymentStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(hundred.getPaymentStatus()).isEqualTo(PaymentStatus.PENDING);
    }

    @Test
    void doesNotApplyTheLkrMinimumToUsdCheckout() {
        User donor = publicDonor("Akila " + suffix());
        signIn(donor);
        PayHereCheckoutRequest request = request(10);
        request.setCurrency(CurrencyType.USD);

        PayHereCheckoutResponse checkout = donationPaymentService.startCardCheckout(request);

        assertThat(checkout.getFields()).containsEntry("amount", "10.00").containsEntry("currency", "USD");
    }

    @Test
    void checkoutCreatesPendingRecordsAndDoesNotSendAReceipt() {
        User donor = publicDonor("Akila " + suffix());
        signIn(donor);

        PayHereCheckoutResponse checkout = donationPaymentService.startCardCheckout(request(1500));

        assertThat(checkout.getCheckoutUrl()).isEqualTo("https://sandbox.payhere.lk/pay/checkout");
        assertThat(checkout.getPaymentStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(checkout.getDonationStatus()).isEqualTo(DonationStatus.PENDING);
        assertThat(checkout.getFields())
                .containsEntry("merchant_id", MERCHANT_ID)
                .containsEntry("order_id", checkout.getOrderId())
                .containsEntry("amount", "1500.00")
                .containsEntry("currency", "LKR")
                .containsEntry("notify_url", "https://akilaabeysekara.com/api/v1/donation-payments/payhere/notify")
                .containsEntry("return_url", "https://akilaabeysekara.com/donations/payment/return?order_id=" + checkout.getOrderId())
                .containsEntry("cancel_url", "https://akilaabeysekara.com/donations/payment/cancel?order_id=" + checkout.getOrderId())
                .doesNotContainKey("merchant_secret")
                .doesNotContainValue(SECRET);
        assertThat(checkout.getFields().get("hash")).isEqualTo(PayHereSignatures.checkoutHash(
                MERCHANT_ID, checkout.getOrderId(), "1500.00", "LKR", SECRET));
        assertThat(checkout.getFields().values()).noneMatch(value -> value != null && value.contains("4242"));

        DonationPayment payment = paymentRepository.findByTransactionReference(checkout.getOrderId()).orElseThrow();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getPaymentMethod()).isEqualTo(PaymentMethod.CARD);
        assertThat(payment.getCardLast4()).isNull();
        assertThat(payment.getCardBrand()).isNull();
        assertThat(payment.getDonation().getStatus()).isEqualTo(DonationStatus.PENDING);
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void checkoutReturnsTheDonorToTheCallingFrontendOrigin() {
        User donor = publicDonor("Akila " + suffix());
        signIn(donor);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Origin", "https://drras-frontend.vercel.app");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        PayHereCheckoutResponse checkout = donationPaymentService.startCardCheckout(request(1500));

        assertThat(checkout.getFields())
                .containsEntry("notify_url", "https://akilaabeysekara.com/api/v1/donation-payments/payhere/notify")
                .containsEntry("return_url",
                        "https://drras-frontend.vercel.app/donations/payment/return?order_id=" + checkout.getOrderId())
                .containsEntry("cancel_url",
                        "https://drras-frontend.vercel.app/donations/payment/cancel?order_id=" + checkout.getOrderId());
    }

    @Test
    void successfulNotificationConfirmsTheDonationAndSendsOneReceipt() {
        PayHereCheckoutResponse checkout = pendingCheckout();
        donationPaymentService.applyPayHereNotification(notice(checkout, "2", "1500.00", "LKR", "4242424242424242"));

        DonationPayment payment = reloaded(checkout);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payment.getCardLast4()).isEqualTo("4242");
        assertThat(payment.getCardBrand()).isEqualTo("VISA");
        assertThat(payment.getGatewayPaymentId()).startsWith("PH");
        assertThat(payment.getDonation().getStatus()).isEqualTo(DonationStatus.VERIFIED);
        assertThat(payment.getReceiptEmailStatus()).isEqualTo(ReceiptEmailStatus.SENT);
        assertThat(payment.getReceiptEmailSentAt()).isNotNull();
        assertThat(donationEventRepository.findByDonation_IdOrderByCreatedAtAscIdAsc(payment.getDonation().getId()))
                .hasSize(2);

        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailService, times(1)).send(sent.capture());
        EmailMessage receipt = sent.getValue();
        assertThat(receipt.subject()).isEqualTo("DRRAS - Donation Payment Receipt");
        assertThat(receipt.to()).contains("@drras.test");
        assertThat(receipt.text())
                .contains("Akila")
                .contains("1500.00")
                .contains("LKR")
                .contains("Visa ending 4242")
                .contains(payment.getGatewayPaymentId())
                .contains(payment.getDonation().getId().toString())
                .contains("SUCCESSFUL / VERIFIED")
                .doesNotContain("4242424242424242")
                .doesNotContain("1229")
                .doesNotContain(SECRET);
        assertThat(receipt.html())
                .contains("1500.00")
                .contains("LKR")
                .contains(payment.getGatewayPaymentId())
                .doesNotContain("4242424242424242")
                .doesNotContain(SECRET);
        assertThat(receipt.attachments()).hasSize(1);
        assertThat(receipt.attachments().get(0).filename()).isEqualTo("DRRAS-Donation-Receipt.pdf");
        assertThat(receipt.attachments().get(0).contentType()).isEqualTo("application/pdf");
        assertThat(new String(receipt.attachments().get(0).content(), 0, 4)).isEqualTo("%PDF");

        donationPaymentService.applyPayHereNotification(notice(checkout, "2", "1500.00", "LKR", "4242424242424242"));
        DonationPayment repeated = reloaded(checkout);
        assertThat(donationEventRepository.findByDonation_IdOrderByCreatedAtAscIdAsc(payment.getDonation().getId()))
                .hasSize(2);
        assertThat(repeated.getReceiptEmailStatus()).isEqualTo(ReceiptEmailStatus.SENT);
        verify(emailService, times(1)).send(any(EmailMessage.class));
    }

    @Test
    void failedCancelledAndPendingNotificationsDoNotConfirmOrEmail() {
        PayHereCheckoutResponse pending = pendingCheckout();
        donationPaymentService.applyPayHereNotification(notice(pending, "0", "1500.00", "LKR", "************4242"));
        DonationPayment stillPending = reloaded(pending);
        assertThat(stillPending.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(stillPending.getDonation().getStatus()).isEqualTo(DonationStatus.PENDING);
        assertThatThrownBy(() -> donationService.verifyDonation(stillPending.getDonation().getId()))
                .isInstanceOf(CustomException.class)
                .hasMessage("A monetary donation needs a received payment before it can be verified");

        PayHereCheckoutResponse failed = pendingCheckout();
        donationPaymentService.applyPayHereNotification(notice(failed, "-2", "1500.00", "LKR", "************1111"));
        DonationPayment failedPayment = reloaded(failed);
        assertThat(failedPayment.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(failedPayment.getDonation().getStatus()).isEqualTo(DonationStatus.REJECTED);
        assertThat(failedPayment.getCardLast4()).isEqualTo("1111");

        PayHereCheckoutResponse cancelled = pendingCheckout();
        donationPaymentService.applyPayHereNotification(notice(cancelled, "-1", "1500.00", "LKR", null));
        DonationPayment cancelledPayment = reloaded(cancelled);
        assertThat(cancelledPayment.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
        assertThat(cancelledPayment.getDonation().getStatus()).isEqualTo(DonationStatus.REJECTED);
        assertThat(cancelledPayment.getCardLast4()).isNull();

        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void readingPaymentStatusAfterCheckoutDoesNotSendAReceipt() {
        PayHereCheckoutResponse checkout = pendingCheckout();

        donationPaymentService.cardPaymentStatus(checkout.getOrderId());

        DonationPayment payment = reloaded(checkout);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getDonation().getStatus()).isEqualTo(DonationStatus.PENDING);
        assertThat(payment.getReceiptEmailStatus()).isNull();
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void missingDonorEmailDoesNotInvalidateAVerifiedPayment() {
        PayHereCheckoutResponse checkout = pendingCheckout();
        DonationPayment pending = reloaded(checkout);
        Donor donor = donorRepository.findById(pending.getDonation().getDonor().getId()).orElseThrow();
        jdbcTemplate.update("UPDATE donor SET email = '' WHERE email = ?", donor.getEmail());

        donationPaymentService.applyPayHereNotification(notice(checkout, "2", "1500.00", "LKR", "************4242"));

        DonationPayment payment = reloaded(checkout);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payment.getDonation().getStatus()).isEqualTo(DonationStatus.VERIFIED);
        assertThat(payment.getReceiptEmailStatus()).isEqualTo(ReceiptEmailStatus.SKIPPED);
        assertThat(payment.getReceiptEmailSentAt()).isNull();
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void emailDeliveryFailureDoesNotInvalidateAVerifiedPayment() {
        when(emailService.send(any(EmailMessage.class))).thenReturn(false);
        PayHereCheckoutResponse checkout = pendingCheckout();

        donationPaymentService.applyPayHereNotification(notice(checkout, "2", "1500.00", "LKR", "************4242"));

        DonationPayment payment = reloaded(checkout);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payment.getDonation().getStatus()).isEqualTo(DonationStatus.VERIFIED);
        assertThat(payment.getReceiptEmailStatus()).isEqualTo(ReceiptEmailStatus.FAILED);
        assertThat(payment.getReceiptEmailSentAt()).isNull();
        verify(emailService, times(1)).send(any(EmailMessage.class));

        donationPaymentService.applyPayHereNotification(notice(checkout, "2", "1500.00", "LKR", "************4242"));
        verify(emailService, times(1)).send(any(EmailMessage.class));
        assertThat(reloaded(checkout).getStatus()).isEqualTo(PaymentStatus.SUCCESS);
    }

    @Test
    void chargebackRemovesAConfirmedDonationFromReceivedFunds() {
        PayHereCheckoutResponse checkout = pendingCheckout();
        donationPaymentService.applyPayHereNotification(notice(checkout, "2", "1500.00", "LKR", "************4242"));
        donationPaymentService.applyPayHereNotification(notice(checkout, "-3", "1500.00", "LKR", "************4242"));

        DonationPayment payment = reloaded(checkout);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CHARGEDBACK);
        assertThat(payment.getDonation().getStatus()).isEqualTo(DonationStatus.REJECTED);
        verify(emailService, times(1)).send(any(EmailMessage.class));
    }

    @Test
    void invalidNotificationsDoNotModifyThePayment() {
        PayHereCheckoutResponse checkout = pendingCheckout();
        DonationPayment before = reloaded(checkout);
        int events = donationEventRepository.findByDonation_IdOrderByCreatedAtAscIdAsc(before.getDonation().getId()).size();

        Map<String, String> badSignature = notice(checkout, "2", "1500.00", "LKR", "************4242");
        badSignature.put("md5sig", "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
        assertThatThrownBy(() -> donationPaymentService.applyPayHereNotification(badSignature))
                .isInstanceOf(CustomException.class)
                .hasMessage("PayHere notification checksum is not valid");

        Map<String, String> wrongMerchant = notice(checkout, "2", "1500.00", "LKR", "************4242");
        wrongMerchant.put("merchant_id", "9999999");
        assertThatThrownBy(() -> donationPaymentService.applyPayHereNotification(wrongMerchant))
                .isInstanceOf(CustomException.class)
                .hasMessage("PayHere merchant id does not match");

        Map<String, String> wrongAmount = notice(checkout, "2", "10.00", "LKR", "************4242");
        assertThatThrownBy(() -> donationPaymentService.applyPayHereNotification(wrongAmount))
                .isInstanceOf(CustomException.class)
                .hasMessage("PayHere amount does not match the payment");

        Map<String, String> wrongCurrency = notice(checkout, "2", "1500.00", "USD", "************4242");
        assertThatThrownBy(() -> donationPaymentService.applyPayHereNotification(wrongCurrency))
                .isInstanceOf(CustomException.class)
                .hasMessage("PayHere currency does not match the payment");

        Map<String, String> unknown = notice(checkout, "2", "1500.00", "LKR", "************4242");
        unknown.put("order_id", "DRRASUNKNOWNORDER");
        unknown.put("md5sig", PayHereSignatures.notificationHash(
                MERCHANT_ID, "DRRASUNKNOWNORDER", "1500.00", "LKR", "2", SECRET));
        assertThatThrownBy(() -> donationPaymentService.applyPayHereNotification(unknown))
                .isInstanceOf(CustomException.class)
                .hasMessage("Payment not found");

        Map<String, String> incomplete = notice(checkout, "2", "1500.00", "LKR", "************4242");
        incomplete.remove("md5sig");
        assertThatThrownBy(() -> donationPaymentService.applyPayHereNotification(incomplete))
                .isInstanceOf(CustomException.class)
                .hasMessage("PayHere notification is incomplete");

        DonationPayment after = reloaded(checkout);
        assertThat(after.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(after.getDonation().getStatus()).isEqualTo(DonationStatus.PENDING);
        assertThat(after.getUpdatedAt()).isEqualTo(before.getUpdatedAt());
        assertThat(donationEventRepository.findByDonation_IdOrderByCreatedAtAscIdAsc(after.getDonation().getId()))
                .hasSize(events);
        verify(emailService, never()).send(any(EmailMessage.class));
    }

    @Test
    void cashPaymentStillSendsAReceiptAndCanBeVerifiedByAnOfficer() {
        StaffSessions.signIn(userRepository, "payhere-officer-" + suffix() + "@drras.test", "payhere_officer_" + suffix());
        Donor donor = new Donor();
        donor.setName("Cash Donor");
        donor.setEmail("cash-" + suffix() + "@drras.test");
        donor.setPhone("0712345678");
        donor = donorRepository.save(donor);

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
        DonationPaymentDTO created = donationPaymentService.createPayment(payment);

        assertThat(created.getStatus()).isEqualTo(PaymentStatus.RECORDED);
        assertThat(created.getReceiptEmail()).isEqualTo(donor.getEmail());
        DonationDTO verified = donationService.verifyDonation(UUID.fromString(donation.getId()));
        assertThat(verified.getStatus()).isEqualTo(DonationStatus.VERIFIED);
        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailService, times(2)).send(sent.capture());
        EmailMessage pending = sent.getAllValues().get(0);
        EmailMessage confirmed = sent.getAllValues().get(1);
        assertThat(pending.attachments()).isEmpty();
        assertThat(pending.text()).contains("awaiting verification").doesNotContain("SUCCESSFUL / VERIFIED");
        assertThat(pending.html())
                .contains("https://drras.akilaabeysekara.com/images/drras-logo.png")
                .contains("AWAITING VERIFICATION");
        assertThat(confirmed.subject()).isEqualTo("DRRAS - Donation Payment Receipt");
        assertThat(confirmed.attachments()).hasSize(1);
        assertThat(confirmed.attachments().get(0).filename()).isEqualTo("DRRAS-Donation-Receipt.pdf");
        assertThat(new String(confirmed.attachments().get(0).content(), 0, 4)).isEqualTo("%PDF");
        DonationPayment stored = paymentRepository.findByTransactionReference(payment.getTransactionReference()).orElseThrow();
        assertThat(stored.getReceiptEmailStatus()).isEqualTo(ReceiptEmailStatus.SENT);
    }

    @Test
    void anotherDonorCannotReadThePaymentStatus() {
        PayHereCheckoutResponse checkout = pendingCheckout();
        User stranger = publicDonor("Nimal " + suffix());
        signIn(stranger);

        assertThatThrownBy(() -> donationPaymentService.cardPaymentStatus(checkout.getOrderId()))
                .isInstanceOf(CustomException.class)
                .hasMessage("Payment not found");
    }

    private PayHereCheckoutResponse pendingCheckout() {
        User donor = publicDonor("Akila " + suffix());
        signIn(donor);
        return donationPaymentService.startCardCheckout(request(1500));
    }

    private DonationPayment reloaded(PayHereCheckoutResponse checkout) {
        DonationPayment payment = paymentRepository.findByTransactionReference(checkout.getOrderId()).orElseThrow();
        Donation donation = donationRepository.findById(payment.getDonation().getId()).orElseThrow();
        payment.setDonation(donation);
        return payment;
    }

    private Map<String, String> notice(
            PayHereCheckoutResponse checkout,
            String statusCode,
            String amount,
            String currency,
            String cardNo) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("merchant_id", MERCHANT_ID);
        form.put("order_id", checkout.getOrderId());
        form.put("payment_id", "PH" + checkout.getOrderId().substring(5, 17));
        form.put("payhere_amount", amount);
        form.put("payhere_currency", currency);
        form.put("status_code", statusCode);
        form.put("md5sig", PayHereSignatures.notificationHash(
                MERCHANT_ID, checkout.getOrderId(), amount, currency, statusCode, SECRET));
        form.put("method", "VISA");
        form.put("status_message", "Sandbox notification");
        if (cardNo != null) {
            form.put("card_no", cardNo);
        }
        form.put("card_expiry", "1229");
        form.put("custom_1", checkout.getDonationId());
        form.put("custom_2", checkout.getPaymentId());
        return form;
    }

    private static PayHereCheckoutRequest request(double amount) {
        PayHereCheckoutRequest request = new PayHereCheckoutRequest();
        request.setAmount(amount);
        request.setCurrency(CurrencyType.LKR);
        request.setAddress("12 Temple Road");
        request.setCity("Colombo");
        request.setCountry("Sri Lanka");
        return request;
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
