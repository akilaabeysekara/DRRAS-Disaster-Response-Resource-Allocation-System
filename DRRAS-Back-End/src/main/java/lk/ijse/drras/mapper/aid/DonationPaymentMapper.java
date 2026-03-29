package lk.ijse.drras.mapper.aid;

import lk.ijse.drras.dto.aid.donationpayment.DonationPaymentInternalDTO;
import lk.ijse.drras.dto.aid.donationpayment.DonationPaymentCreateDTO;
import lk.ijse.drras.dto.aid.donationpayment.DonationPaymentUpdateDTO;
import lk.ijse.drras.dto.aid.donationpayment.DonationPaymentResponseDTO;
import lk.ijse.drras.entity.aid.Donation;
import lk.ijse.drras.entity.aid.DonationPayment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DonationPaymentMapper {

    // RequestDTO >>>> Entity
    public DonationPayment toEntity(DonationPaymentCreateDTO dto, Donation donation) {

        DonationPayment payment = new DonationPayment();

        payment.setOriginalAmount(dto.getOriginalAmount());
        payment.setCurrency(dto.getCurrency());
        payment.setExchangeRate(dto.getExchangeRate());
        payment.setAmountLkr(dto.getAmountLkr());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setTransactionReference(dto.getTransactionReference());
        payment.setDonation(donation);

        return payment;
    }

    // Entity >>>> ResponseDTO
    public DonationPaymentResponseDTO toResponseDTO(DonationPayment entity) {

        DonationPaymentResponseDTO dto = new DonationPaymentResponseDTO();

        dto.setId(entity.getId());
        dto.setOriginalAmount(entity.getOriginalAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setExchangeRate(entity.getExchangeRate());
        dto.setAmountLkr(entity.getAmountLkr());
        dto.setPaymentMethod(entity.getPaymentMethod());
        dto.setTransactionReference(entity.getTransactionReference());

        if (entity.getDonation() != null) {
            dto.setDonationId(entity.getDonation().getId());
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    // Entity >>>> DTO
    public DonationPaymentInternalDTO toDTO(DonationPayment entity) {

        DonationPaymentInternalDTO dto = new DonationPaymentInternalDTO();

        dto.setId(entity.getId());
        dto.setOriginalAmount(entity.getOriginalAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setExchangeRate(entity.getExchangeRate());
        dto.setAmountLkr(entity.getAmountLkr());
        dto.setPaymentMethod(entity.getPaymentMethod());
        dto.setTransactionReference(entity.getTransactionReference());

        if (entity.getDonation() != null) {
            dto.setDonationId(entity.getDonation().getId());
        }

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(DonationPayment entity, DonationPaymentUpdateDTO dto) {

        if (dto.getOriginalAmount() != null) {
            entity.setOriginalAmount(dto.getOriginalAmount());
        }

        if (dto.getCurrency() != null) {
            entity.setCurrency(dto.getCurrency());
        }

        if (dto.getExchangeRate() != null) {
            entity.setExchangeRate(dto.getExchangeRate());
        }

        if (dto.getAmountLkr() != null) {
            entity.setAmountLkr(dto.getAmountLkr());
        }

        if (dto.getPaymentMethod() != null) {
            entity.setPaymentMethod(dto.getPaymentMethod());
        }

        if (dto.getTransactionReference() != null) {
            entity.setTransactionReference(dto.getTransactionReference());
        }
    }

    // Entity List >>>> ResponseDTO List
    public List<DonationPaymentResponseDTO> toResponseDTOList(List<DonationPayment> list) {
        return list.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}