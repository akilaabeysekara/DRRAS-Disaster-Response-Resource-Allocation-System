package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DonationPaymentDTO;
import lk.ijse.drras.entity.Donation;
import lk.ijse.drras.entity.DonationPayment;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DonationPaymentRepository;
import lk.ijse.drras.repository.DonationRepository;
import lk.ijse.drras.service.DonationPaymentService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DonationPaymentServiceImpl implements DonationPaymentService {

    private final DonationPaymentRepository paymentRepository;
    private final DonationRepository donationRepository;
    private final ModelMapper modelMapper;

    //Create payment
    @Override
    public DonationPaymentDTO createPayment(DonationPaymentDTO dto) {

        Donation donation = donationRepository.findById(UUID.fromString(dto.getDonationId()))
                .orElseThrow(() -> new CustomException("Donation not found"));

        DonationPayment payment = modelMapper.map(dto, DonationPayment.class);

        payment.setDonation(donation);

        DonationPayment saved = paymentRepository.save(payment);

        return convertToDTO(saved);
    }

    //Update payment
    @Override
    public DonationPaymentDTO updatePayment(UUID id, DonationPaymentDTO dto) {

        DonationPayment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found"));

        if (dto.getAmount() != null) {
            payment.setAmount(dto.getAmount());
        }

        if (dto.getCurrency() != null) {
            payment.setCurrency(dto.getCurrency());
        }

        if (dto.getPaymentMethod() != null) {
            payment.setPaymentMethod(dto.getPaymentMethod());
        }

        if (dto.getTransactionReference() != null) {
            payment.setTransactionReference(dto.getTransactionReference());
        }

        if (dto.getDonationId() != null &&
                !dto.getDonationId().equals(payment.getDonation().getId().toString())) {

            Donation donation = donationRepository.findById(UUID.fromString(dto.getDonationId()))
                    .orElseThrow(() -> new CustomException("Donation not found"));

            payment.setDonation(donation);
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

    //Delete
    @Override
    public void deletePayment(UUID id) {

        DonationPayment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found"));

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
}