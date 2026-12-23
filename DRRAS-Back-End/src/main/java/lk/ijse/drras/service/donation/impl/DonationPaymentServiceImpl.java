package lk.ijse.drras.service.donation.impl;

import lk.ijse.drras.config.PayHereProperties;
import lk.ijse.drras.dto.donation.AcceptedCardDTO;
import lk.ijse.drras.dto.donation.CardPaymentStatus;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.dto.donation.PayHereCheckoutRequest;
import lk.ijse.drras.dto.donation.PayHereCheckoutResponse;
import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationEvent;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.enums.donation.CardBrand;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.donation.DonationEventType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonationEventRepository;
import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lk.ijse.drras.repository.donation.DonationRepository;
import lk.ijse.drras.repository.donation.DonorRepository;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.service.donation.PublicDonorLink;
import lk.ijse.drras.service.mail.DonationReceiptDelivery;
import lk.ijse.drras.service.mail.DonationReceiptMailer;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.util.PageResponse;
import lk.ijse.drras.util.PayHereCallbackUrls;
import lk.ijse.drras.util.PayHereCardDetails;
import lk.ijse.drras.util.PayHereSignatures;
import lk.ijse.drras.util.PayHereStatuses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DonationPaymentServiceImpl implements DonationPaymentService {

    private static final String CHECKOUT_ITEM = "Disaster relief donation";
    private static final BigDecimal MIN_LKR_ONLINE_DONATION = new BigDecimal("50.00");
    private static final String MIN_LKR_ONLINE_DONATION_MESSAGE =
            "Minimum online donation amount is LKR 50.00.";

    private final DonationPaymentRepository paymentRepository;
    private final DonationRepository donationRepository;
    private final DonationEventRepository donationEventRepository;
    private final DonorRepository donorRepository;
    private final PublicDonorLink publicDonorLink;
    private final ActingUser actingUser;
    private final ModelMapper modelMapper;
    private final DonationReceiptMailer receiptMailer;
    private final DonationReceiptDelivery receiptDelivery;
    private final PayHereProperties payHere;

    @Value("${drras.cors.allowed-origins:}")
    private List<String> corsAllowedOrigins;

    @Override
    @Transactional
    public DonationPaymentDTO createPayment(DonationPaymentDTO dto) {
        Donation donation = openMoneyDonation(dto.getDonationId());
        requireAmount(dto.getAmount());
        DonationPayment payment = modelMapper.map(dto, DonationPayment.class);
        payment.setDonation(donation);
        payment.setStatus(PaymentStatus.RECORDED);
        payment.setGatewayPaymentId(null);
        payment.setGatewayStatusCode(null);
        payment.setTransactionReference(requireReference(dto.getTransactionReference(), null));
        requireLedgerShape(payment);
        DonationPayment saved = paymentRepository.save(payment);
        DonationPaymentDTO created = convertToDTO(saved);
        created.setReceiptEmail(receiptMailer.send(saved));
        return created;
    }

    @Override
    public List<AcceptedCardDTO> acceptedCards() {
        return Arrays.stream(CardBrand.values()).map(brand -> {
            AcceptedCardDTO card = new AcceptedCardDTO();
            card.setCode(brand.name());
            card.setName(brand.displayName());
            return card;
        }).toList();
    }

    @Override
    @Transactional
    public PayHereCheckoutResponse startCardCheckout(PayHereCheckoutRequest request) {
        requirePayHereConfigured();
        if (request.getCurrency() == null) {
            throw new CustomException("Currency is required");
        }
        BigDecimal amount = money(request.getAmount());
        requireOnlineDonationAmount(amount, request.getCurrency());
        User actor = actingUser.require();
        Donor donor = actor.getRole() == UserRole.PUBLIC
                ? publicDonorLink.ensure(actor)
                : donorRepository.findByUser_Id(actor.getId())
                        .orElseThrow(() -> new CustomException("A public account pays by card"));
        Payer payer = payer(donor, request);
        String orderId = newOrderId();

        Donation donation = new Donation();
        donation.setType(DonationType.MONEY);
        donation.setStatus(DonationStatus.PENDING);
        donation.setDonor(donor);
        donation = donationRepository.save(donation);

        DonationPayment payment = new DonationPayment();
        payment.setDonation(donation);
        payment.setAmount(amount.doubleValue());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionReference(orderId);
        payment.setCardBrand(null);
        payment.setCardLast4(null);
        payment = paymentRepository.save(payment);

        String formattedAmount = PayHereSignatures.formatAmount(amount);
        String hash = PayHereSignatures.checkoutHash(
                payHere.getMerchantId().trim(),
                orderId,
                formattedAmount,
                request.getCurrency().name(),
                payHere.getMerchantSecret());
        Map<String, String> fields = checkoutFields(payer, orderId, formattedAmount, request, donation, payment, hash);

        record(donation, DonationEventType.REGISTERED,
                "PayHere checkout started. Reference " + orderId
                        + ". Card details are collected by PayHere. The donation stays pending until a verified notification.");

        PayHereCheckoutResponse response = new PayHereCheckoutResponse();
        response.setCheckoutUrl(normalizeCheckoutUrl());
        response.setOrderId(orderId);
        response.setDonationId(donation.getId().toString());
        response.setPaymentId(payment.getId().toString());
        response.setDonationStatus(donation.getStatus());
        response.setPaymentStatus(payment.getStatus());
        response.setFields(fields);
        log.info("PayHere checkout started for order {}", orderId);
        return response;
    }

    @Override
    @Transactional
    public void applyPayHereNotification(Map<String, String> form) {
        requirePayHereConfigured();
        Map<String, String> posted = form == null ? Map.of() : form;
        String merchantId = text(posted.get("merchant_id"));
        if (!PayHereSignatures.matches(payHere.getMerchantId().trim(), merchantId)) {
            throw new CustomException("PayHere merchant id does not match");
        }
        String orderId = required(posted, "order_id");
        String amount = required(posted, "payhere_amount");
        String currency = required(posted, "payhere_currency");
        String statusCode = required(posted, "status_code");
        String signature = required(posted, "md5sig");
        String expected = PayHereSignatures.notificationHash(
                payHere.getMerchantId().trim(),
                orderId,
                amount,
                currency,
                statusCode,
                payHere.getMerchantSecret());
        if (!PayHereSignatures.matches(expected, signature)) {
            throw new CustomException("PayHere notification checksum is not valid");
        }
        DonationPayment payment = paymentRepository.findByTransactionReferenceForUpdate(orderId)
                .orElseThrow(() -> new CustomException("Payment not found"));
        if (payment.getPaymentMethod() != PaymentMethod.CARD || payment.getStatus() == PaymentStatus.RECORDED) {
            throw new CustomException("Payment not found");
        }
        BigDecimal received = parseAmount(amount);
        BigDecimal stored = BigDecimal.valueOf(payment.getAmount()).setScale(2, RoundingMode.HALF_UP);
        if (received.compareTo(stored) != 0) {
            throw new CustomException("PayHere amount does not match the payment");
        }
        if (!payment.getCurrency().name().equals(currency)) {
            throw new CustomException("PayHere currency does not match the payment");
        }
        verifyAssociation(payment, posted);
        PaymentStatus next = PayHereStatuses.fromCode(statusCode);
        if (next == null) {
            throw new CustomException("PayHere status code is not recognized");
        }
        applyStatus(payment, next, posted, statusCode);
    }

    @Override
    @Transactional(readOnly = true)
    public CardPaymentStatus cardPaymentStatus(String orderId) {
        User actor = actingUser.require();
        DonationPayment payment = paymentRepository.findByTransactionReference(orderId == null ? "" : orderId.trim())
                .orElseThrow(() -> new CustomException("Payment not found"));
        if (payment.getPaymentMethod() != PaymentMethod.CARD) {
            throw new CustomException("Payment not found");
        }
        Donor donor = payment.getDonation().getDonor();
        boolean staff = actor.getRole() == UserRole.ADMIN || actor.getRole() == UserRole.OFFICER;
        boolean owner = donor.getUser() != null && donor.getUser().getId().equals(actor.getId());
        if (!staff && !owner) {
            throw new CustomException("Payment not found");
        }
        CardPaymentStatus status = new CardPaymentStatus();
        status.setOrderId(payment.getTransactionReference());
        status.setDonationId(payment.getDonation().getId().toString());
        status.setPaymentId(payment.getId().toString());
        status.setPaymentStatus(payment.getStatus());
        status.setDonationStatus(payment.getDonation().getStatus());
        status.setAmount(payment.getAmount());
        status.setCurrency(payment.getCurrency());
        status.setCardBrand(payment.getCardBrand());
        status.setCardLast4(payment.getCardLast4());
        status.setGatewayPaymentId(payment.getGatewayPaymentId());
        return status;
    }

    @Override
    @Transactional
    public DonationPaymentDTO updatePayment(UUID id, DonationPaymentDTO dto) {
        DonationPayment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found"));
        requireManualPayment(payment);
        requirePending(payment.getDonation());

        if (dto.getAmount() != null) {
            requireAmount(dto.getAmount());
            payment.setAmount(dto.getAmount());
        }

        if (dto.getCurrency() != null) {
            payment.setCurrency(dto.getCurrency());
        }

        if (dto.getPaymentMethod() != null) {
            payment.setPaymentMethod(dto.getPaymentMethod());
        }

        if (dto.getTransactionReference() != null
                && !dto.getTransactionReference().equals(payment.getTransactionReference())) {
            requireReference(dto.getTransactionReference(), payment.getId());
            payment.setTransactionReference(dto.getTransactionReference().trim());
        }

        if (dto.getDonationId() != null &&
                !dto.getDonationId().equals(payment.getDonation().getId().toString())) {
            payment.setDonation(openMoneyDonation(dto.getDonationId()));
        }

        if (dto.getCardBrand() != null) {
            payment.setCardBrand(dto.getCardBrand());
        }
        if (dto.getCardLast4() != null) {
            payment.setCardLast4(dto.getCardLast4());
        }

        requireLedgerShape(payment);
        DonationPayment updated = paymentRepository.save(payment);

        return convertToDTO(updated);
    }

    @Override
    public DonationPaymentDTO getPaymentById(UUID id) {
        DonationPayment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found"));
        return convertToDTO(payment);
    }

    @Override
    public List<DonationPaymentDTO> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonationPaymentDTO> pagePayments(Pageable pageable) {
        return PageResponse.of(paymentRepository.findAll(pageable), this::convertToDTO);
    }

    @Override
    @Transactional
    public void deletePayment(UUID id) {
        DonationPayment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found"));
        requireManualPayment(payment);
        requirePending(payment.getDonation());
        paymentRepository.delete(payment);
    }

    private void applyStatus(DonationPayment payment, PaymentStatus next, Map<String, String> posted, String statusCode) {
        PaymentStatus current = payment.getStatus();
        if (current == next) {
            log.info("PayHere notification left order {} unchanged at status {}", payment.getTransactionReference(), statusCode);
            return;
        }
        if (!current.canMoveTo(next)) {
            throw new CustomException("PayHere notification does not match the payment state");
        }
        Donation donation = donationRepository.findByIdForUpdate(payment.getDonation().getId())
                .orElseThrow(() -> new CustomException("Donation not found"));
        String last4 = PayHereCardDetails.last4(posted.get("card_no"));
        String brand = PayHereCardDetails.brand(posted.get("method"));
        if (last4 != null) {
            payment.setCardLast4(last4);
        }
        if (brand != null) {
            payment.setCardBrand(brand);
        }
        String gatewayPaymentId = text(posted.get("payment_id"));
        if (gatewayPaymentId != null) {
            if (paymentRepository.existsByGatewayPaymentIdAndIdNot(gatewayPaymentId, payment.getId())) {
                throw new CustomException("PayHere payment id is already recorded");
            }
            payment.setGatewayPaymentId(gatewayPaymentId);
        }
        payment.setGatewayStatusCode(statusCode);
        payment.setStatus(next);
        payment.setDonation(donation);
        switch (next) {
            case SUCCESS -> confirmCapturedPayment(donation, payment, last4);
            case FAILED -> decline(donation, "PayHere reported the card payment failed. The donation was not received.");
            case CANCELLED -> decline(donation, "PayHere reported the card payment was cancelled. The donation was not received.");
            case CHARGEDBACK -> chargeback(donation, payment);
            case PENDING -> {
                // A pending notification does not confirm the donation and does not send a receipt.
            }
            default -> throw new CustomException("PayHere notification does not match the payment state");
        }
        paymentRepository.save(payment);
        log.info("PayHere notification applied for order {} status {}", payment.getTransactionReference(), statusCode);
    }

    private void confirmCapturedPayment(Donation donation, DonationPayment payment, String last4) {
        if (donation.getStatus() == DonationStatus.PENDING) {
            donation.setStatus(DonationStatus.VERIFIED);
            donationRepository.save(donation);
            String card = last4 == null ? "card details were not supplied" : "card ending " + last4;
            record(donation, DonationEventType.VERIFIED,
                    "PayHere confirmed the card payment. Reference " + payment.getTransactionReference()
                            + ". " + card + ".");
            sendReceiptAfterCommit(payment);
            return;
        }
        if (donation.getStatus() == DonationStatus.REJECTED) {
            record(donation, DonationEventType.REGISTERED,
                    "PayHere captured funds after the donation was rejected. Reference "
                            + payment.getTransactionReference() + ". An officer must reconcile this payment.");
        }
    }

    private void decline(Donation donation, String message) {
        if (donation.getStatus() == DonationStatus.PENDING) {
            donation.setStatus(DonationStatus.REJECTED);
            donationRepository.save(donation);
            record(donation, DonationEventType.REJECTED, message);
        }
    }

    private void chargeback(Donation donation, DonationPayment payment) {
        if (donation.getStatus() == DonationStatus.VERIFIED || donation.getStatus() == DonationStatus.PENDING) {
            donation.setStatus(DonationStatus.REJECTED);
            donationRepository.save(donation);
        }
        record(donation, DonationEventType.REJECTED,
                "PayHere reported a chargeback. Reference " + payment.getTransactionReference()
                        + ". The donation is not treated as received funds.");
    }

    private void sendReceiptAfterCommit(DonationPayment payment) {
        UUID paymentId = payment.getId();
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            sendReceiptQuietly(paymentId);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                sendReceiptQuietly(paymentId);
            }
        });
    }

    private void sendReceiptQuietly(UUID paymentId) {
        try {
            receiptDelivery.deliverVerifiedPayHereReceipt(paymentId);
        } catch (RuntimeException exception) {
            log.warn("Donation receipt email failed after payment commit ({})", exception.getClass().getSimpleName());
        }
    }

    private void verifyAssociation(DonationPayment payment, Map<String, String> posted) {
        Donation donation = payment.getDonation();
        if (donation == null || donation.getId() == null) {
            throw new CustomException("PayHere order is not linked to a donation");
        }
        String customDonation = text(posted.get("custom_1"));
        if (customDonation != null && !customDonation.equals(donation.getId().toString())) {
            throw new CustomException("PayHere order does not match the donation");
        }
        String customPayment = text(posted.get("custom_2"));
        if (customPayment != null && !customPayment.equals(payment.getId().toString())) {
            throw new CustomException("PayHere order does not match the payment");
        }
    }

    private Map<String, String> checkoutFields(
            Payer payer,
            String orderId,
            String formattedAmount,
            PayHereCheckoutRequest request,
            Donation donation,
            DonationPayment payment,
            String hash) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("merchant_id", payHere.getMerchantId().trim());
        fields.put("return_url", withOrderId(browserCallback(payHere.getReturnUrl()), orderId));
        fields.put("cancel_url", withOrderId(browserCallback(payHere.getCancelUrl()), orderId));
        fields.put("notify_url", payHere.getNotifyUrl().trim());
        fields.put("first_name", payer.firstName());
        fields.put("last_name", payer.lastName());
        fields.put("email", payer.email());
        fields.put("phone", payer.phone());
        fields.put("address", payer.address());
        fields.put("city", payer.city());
        fields.put("country", payer.country());
        fields.put("order_id", orderId);
        fields.put("items", CHECKOUT_ITEM);
        fields.put("currency", request.getCurrency().name());
        fields.put("amount", formattedAmount);
        fields.put("custom_1", donation.getId().toString());
        fields.put("custom_2", payment.getId().toString());
        fields.put("hash", hash);
        return fields;
    }

    private Payer payer(Donor donor, PayHereCheckoutRequest request) {
        if (donor.getEmail() == null || donor.getEmail().isBlank()
                || donor.getPhone() == null || donor.getPhone().isBlank()) {
            throw new CustomException("Donor email and phone are required for card checkout");
        }
        Name name = payerName(donor, request);
        return new Payer(
                name.first(),
                name.last(),
                donor.getEmail().trim(),
                donor.getPhone().trim(),
                fit(request.getAddress(), 200, "Address"),
                fit(request.getCity(), 50, "City"),
                fit(request.getCountry(), 50, "Country"));
    }

    private static Name payerName(Donor donor, PayHereCheckoutRequest request) {
        String stored = donor.getName() == null ? "" : donor.getName().trim();
        int space = stored.indexOf(' ');
        if (space > 0 && space < stored.length() - 1) {
            return new Name(
                    fit(stored.substring(0, space), 50, "First name"),
                    fit(stored.substring(space + 1), 50, "Last name"));
        }
        if (hasText(request.getFirstName()) && hasText(request.getLastName())) {
            return new Name(
                    fit(request.getFirstName(), 50, "First name"),
                    fit(request.getLastName(), 50, "Last name"));
        }
        throw new CustomException("A first and last name are required for card checkout");
    }

    private String newOrderId() {
        String orderId = "DRRAS" + UUID.randomUUID().toString().replace("-", "");
        if (paymentRepository.existsByTransactionReference(orderId)) {
            throw new CustomException("Payment reference has already been recorded");
        }
        return orderId;
    }

    private void requirePayHereConfigured() {
        if (!hasText(payHere.getMerchantId()) || !hasText(payHere.getMerchantSecret())
                || !hasText(payHere.getNotifyUrl()) || !hasText(payHere.getReturnUrl())
                || !hasText(payHere.getCancelUrl())) {
            throw new CustomException("PayHere is not configured");
        }
    }

    private String normalizeCheckoutUrl() {
        String value = payHere.getCheckoutUrl() == null ? "" : payHere.getCheckoutUrl().trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private String browserCallback(String configuredUrl) {
        String configured = configuredUrl == null ? "" : configuredUrl.trim();
        return PayHereCallbackUrls.forBrowserOrigin(
                configured,
                currentOrigin(),
                corsAllowedOrigins);
    }

    private static String currentOrigin() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return null;
        }
        return attributes.getRequest().getHeader("Origin");
    }

    private static String withOrderId(String base, String orderId) {
        String separator = base.contains("?") ? "&" : "?";
        return base + separator + "order_id=" + URLEncoder.encode(orderId, StandardCharsets.UTF_8);
    }

    private DonationPaymentDTO convertToDTO(DonationPayment payment) {
        DonationPaymentDTO dto = new DonationPaymentDTO();
        dto.setId(payment.getId().toString());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setStatus(payment.getStatus());
        dto.setTransactionReference(payment.getTransactionReference());
        dto.setGatewayPaymentId(payment.getGatewayPaymentId());
        dto.setCardBrand(payment.getCardBrand());
        dto.setCardLast4(payment.getCardLast4());
        dto.setDonationId(payment.getDonation().getId().toString());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        return dto;
    }

    private Donation openMoneyDonation(String donationId) {
        Donation donation = donationRepository.findById(UUID.fromString(donationId))
                .orElseThrow(() -> new CustomException("Donation not found"));
        if (donation.getType() != DonationType.MONEY) {
            throw new CustomException("Payments belong on a monetary donation");
        }
        requirePending(donation);
        return donation;
    }

    private static void requirePending(Donation donation) {
        if (donation.getStatus() != DonationStatus.PENDING) {
            throw new CustomException("Donation payments cannot change after verification");
        }
    }

    private static void requireManualPayment(DonationPayment payment) {
        if (payment.getStatus() != PaymentStatus.RECORDED) {
            throw new CustomException("A card checkout payment cannot be edited");
        }
    }

    private static void requireAmount(Double amount) {
        if (amount == null || amount <= 0) {
            throw new CustomException("Payment amount must be positive");
        }
    }

    private static BigDecimal money(Double amount) {
        if (amount == null) {
            throw new CustomException("Payment amount must be positive");
        }
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    private static void requireOnlineDonationAmount(BigDecimal amount, CurrencyType currency) {
        if (amount.compareTo(new BigDecimal("0.01")) < 0) {
            throw new CustomException("Payment amount must be positive");
        }
        if (currency == CurrencyType.LKR && amount.compareTo(MIN_LKR_ONLINE_DONATION) < 0) {
            throw new CustomException(MIN_LKR_ONLINE_DONATION_MESSAGE);
        }
    }

    private static BigDecimal parseAmount(String amount) {
        try {
            return new BigDecimal(amount);
        } catch (NumberFormatException exception) {
            throw new CustomException("PayHere amount is not valid");
        }
    }

    private String requireReference(String reference, UUID currentId) {
        if (reference == null || reference.isBlank()) {
            throw new CustomException("Transaction reference is required");
        }
        String trimmed = reference.trim();
        boolean duplicate = currentId == null
                ? paymentRepository.existsByTransactionReference(trimmed)
                : paymentRepository.existsByTransactionReferenceAndIdNot(trimmed, currentId);
        if (duplicate) {
            throw new CustomException("Payment reference has already been recorded");
        }
        return trimmed;
    }

    private static void requireLedgerShape(DonationPayment payment) {
        if (payment.getPaymentMethod() == PaymentMethod.CASH) {
            if (hasText(payment.getCardBrand()) || hasText(payment.getCardLast4())) {
                throw new CustomException("A cash payment does not take card details");
            }
            payment.setCardBrand(null);
            payment.setCardLast4(null);
            return;
        }
        if (payment.getPaymentMethod() != PaymentMethod.CARD) {
            throw new CustomException("Payment method is not supported");
        }
        CardBrand brand = CardBrand.parse(payment.getCardBrand())
                .orElseThrow(() -> new CustomException("Card brand is not accepted"));
        String last4 = payment.getCardLast4() == null ? "" : payment.getCardLast4().trim();
        if (!last4.chars().allMatch(Character::isDigit) || last4.length() != 4) {
            throw new CustomException("Card last four digits are required");
        }
        payment.setCardBrand(brand.name());
        payment.setCardLast4(last4);
    }

    private void record(Donation donation, DonationEventType type, String message) {
        DonationEvent event = new DonationEvent();
        event.setDonation(donation);
        event.setEventType(type);
        event.setMessage(message.length() > 500 ? message.substring(0, 500) : message);
        donationEventRepository.save(event);
    }

    private static String required(Map<String, String> form, String name) {
        String value = text(form.get(name));
        if (value == null) {
            throw new CustomException("PayHere notification is incomplete");
        }
        return value;
    }

    private static String fit(String value, int max, String label) {
        if (value == null || value.isBlank()) {
            throw new CustomException(label + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > max) {
            throw new CustomException(label + " is too long");
        }
        return trimmed;
    }

    private static String text(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private record Name(String first, String last) {
    }

    private record Payer(
            String firstName,
            String lastName,
            String email,
            String phone,
            String address,
            String city,
            String country) {
    }
}
