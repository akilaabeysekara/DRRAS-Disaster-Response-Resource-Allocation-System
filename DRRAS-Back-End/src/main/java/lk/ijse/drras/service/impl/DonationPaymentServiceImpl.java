package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DonationPaymentDTO;
import lk.ijse.drras.entity.Donation;
import lk.ijse.drras.entity.DonationPayment;
import lk.ijse.drras.enums.DonationStatus;
import lk.ijse.drras.enums.DonationType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DonationPaymentRepository;
import lk.ijse.drras.repository.DonationRepository;
import lk.ijse.drras.service.DonationPaymentService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class DonationPaymentServiceImpl implements DonationPaymentService {

    private final DonationPaymentRepository paymentRepository;
    private final DonationRepository donationRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public DonationPaymentDTO createPayment(DonationPaymentDTO dto) {
        Donation donation = openMoneyDonation(dto.getDonationId());
        requireAmount(dto.getAmount());
        DonationPayment payment = modelMapper.map(dto, DonationPayment.class);
        payment.setDonation(donation);
        payment.setTransactionReference(requireReference(dto.getTransactionReference(), null));
        return convertToDTO(paymentRepository.save(payment));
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
}