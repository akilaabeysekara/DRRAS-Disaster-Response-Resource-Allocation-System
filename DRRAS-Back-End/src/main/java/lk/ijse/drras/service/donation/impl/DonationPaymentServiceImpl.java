package lk.ijse.drras.service.donation.impl;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.service.donation.PublicDonorLink;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.mail.DonationReceiptMailer;


import lk.ijse.drras.dto.donation.AcceptedCardDTO;
import lk.ijse.drras.dto.donation.CardDonationReceipt;
import lk.ijse.drras.dto.donation.CardDonationRequest;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationEvent;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.donation.CardBrand;
import lk.ijse.drras.enums.donation.DonationEventType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonationEventRepository;
import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lk.ijse.drras.repository.donation.DonationRepository;
import lk.ijse.drras.repository.donation.DonorRepository;
import lk.ijse.drras.util.CardAuthorizer;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class DonationPaymentServiceImpl implements DonationPaymentService {

    private final DonationPaymentRepository paymentRepository;
    private final DonationRepository donationRepository;
    private final DonationEventRepository donationEventRepository;
    private final DonorRepository donorRepository;
    private final PublicDonorLink publicDonorLink;
    private final ActingUser actingUser;
    private final ModelMapper modelMapper;
    private final DonationReceiptMailer receiptMailer;

    @Override
    @Transactional
    public DonationPaymentDTO createPayment(DonationPaymentDTO dto) {
        Donation donation = openMoneyDonation(dto.getDonationId());
        requireAmount(dto.getAmount());
        DonationPayment payment = modelMapper.map(dto, DonationPayment.class);
        payment.setDonation(donation);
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
    public CardDonationReceipt chargeCard(CardDonationRequest request) {
        User actor = actingUser.require();
        Donor donor = actor.getRole() == UserRole.PUBLIC
                ? publicDonorLink.ensure(actor)
                : donorRepository.findByUser_Id(actor.getId())
                        .orElseThrow(() -> new CustomException("A public account pays by card"));
        CardAuthorizer.AuthorizedCard card = CardAuthorizer.authorize(
                request.getCardNumber(),
                request.getExpiryMonth(),
                request.getExpiryYear(),
                request.getCvv(),
                LocalDate.now());
        request.setCardNumber(null);
        request.setCvv(null);

        Donation donation = new Donation();
        donation.setType(DonationType.MONEY);
        donation.setStatus(DonationStatus.PENDING);
        donation.setDonor(donor);
        donation = donationRepository.save(donation);

        DonationPayment payment = new DonationPayment();
        payment.setDonation(donation);
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setCardBrand(card.brand());
        payment.setCardLast4(card.last4());
        payment.setTransactionReference(cardReference(card.last4()));
        requireLedgerShape(payment);
        payment = paymentRepository.save(payment);
        String receiptEmail = receiptMailer.send(payment);

        DonationEvent event = new DonationEvent();
        event.setDonation(donation);
        event.setEventType(DonationEventType.REGISTERED);
        event.setMessage("Card payment accepted for " + card.brand() + " ending " + card.last4()
                + ". The card number is not stored."
                + (receiptEmail == null
                ? " A receipt email was not sent."
                : " A receipt was emailed to " + receiptEmail + "."));
        donationEventRepository.save(event);

        CardDonationReceipt receipt = new CardDonationReceipt();
        receipt.setDonationId(donation.getId().toString());
        receipt.setPaymentId(payment.getId().toString());
        receipt.setAmount(payment.getAmount());
        receipt.setCurrency(payment.getCurrency());
        receipt.setCardBrand(card.brand());
        receipt.setCardLast4(card.last4());
        receipt.setTransactionReference(payment.getTransactionReference());
        receipt.setStatus(donation.getStatus());
        receipt.setReceiptEmail(receiptEmail);
        return receipt;
    }

    @Override
    @Transactional
    public DonationPaymentDTO updatePayment(UUID id, DonationPaymentDTO dto) {
        DonationPayment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found"));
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

        requireLedgerShape(payment);
        DonationPayment updated = paymentRepository.save(payment);

        return convertToDTO(updated);
    }

    //Get by id
    @Override
    public DonationPaymentDTO getPaymentById(UUID id) {

        DonationPayment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found"));

        return convertToDTO(payment);
    }

    //Get all
    @Override
    public List<DonationPaymentDTO> getAllPayments() {

        return paymentRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonationPaymentDTO> pagePayments(Pageable pageable) {
        return PageResponse.of(paymentRepository.findAll(pageable), this::convertToDTO);
    }

    //Delete
    @Override
    @Transactional
    public void deletePayment(UUID id) {
        DonationPayment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found"));
        requirePending(payment.getDonation());
        paymentRepository.delete(payment);
    }

    //Entity >>>> DTO
    private DonationPaymentDTO convertToDTO(DonationPayment payment) {

        DonationPaymentDTO dto = new DonationPaymentDTO();

        dto.setId(payment.getId().toString());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setTransactionReference(payment.getTransactionReference());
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

    private static void requireAmount(Double amount) {
        if (amount == null || amount <= 0) {
            throw new CustomException("Payment amount must be positive");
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

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String cardReference(String last4) {
        String reference = "CARD-" + last4 + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        if (paymentRepository.existsByTransactionReference(reference)) {
            throw new CustomException("Payment reference has already been recorded");
        }
        return reference;
    }
}