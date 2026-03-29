package lk.ijse.drras.mapper.aid;

import lk.ijse.drras.dto.aid.donation.DonationInternalDTO;
import lk.ijse.drras.dto.aid.donation.DonationCreateDTO;
import lk.ijse.drras.dto.aid.donation.DonationUpdateDTO;
import lk.ijse.drras.dto.aid.donation.DonationResponseDTO;
import lk.ijse.drras.entity.aid.Donation;
import lk.ijse.drras.entity.person.Donor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonationMapper {

    // RequestDTO >>>> Entity

    public Donation toEntity(DonationCreateDTO dto) {

        Donation donation = new Donation();

        donation.setDonationType(dto.getDonationType());
        donation.setDescription(dto.getDescription());

        if (dto.getDonorId() != null) {
            Donor donor = new Donor();
            donor.setId(dto.getDonorId());
            donation.setDonor(donor);
        }

        return donation;
    }


    // Entity >>>> ResponseDTO

    public DonationResponseDTO toResponse(Donation donation) {

        DonationResponseDTO dto = new DonationResponseDTO();

        dto.setId(donation.getId());
        dto.setDonationType(donation.getDonationType());
        dto.setDescription(donation.getDescription());

        if (donation.getDonor() != null) {
            dto.setDonorId(donation.getDonor().getId());
        }

        if (donation.getItems() != null) {
            dto.setDonationItemIds(
                    donation.getItems().stream()
                            .map(item -> item.getId())
                            .toList()
            );
        }

        if (donation.getPayments() != null) {
            dto.setDonationPaymentIds(
                    donation.getPayments().stream()
                            .map(payment -> payment.getId())
                            .toList()
            );
        }

        dto.setCreatedAt(donation.getCreatedAt());
        dto.setUpdatedAt(donation.getUpdatedAt());

        return dto;
    }


    // Entity >>>> Internal DTO

    public DonationInternalDTO toDTO(Donation donation) {

        DonationInternalDTO dto = new DonationInternalDTO();

        dto.setId(donation.getId());
        dto.setDonationType(donation.getDonationType());
        dto.setDescription(donation.getDescription());

        if (donation.getDonor() != null) {
            dto.setDonorId(donation.getDonor().getId());
        }

        if (donation.getItems() != null) {
            dto.setDonationItemIds(
                    donation.getItems().stream()
                            .map(item -> item.getId())
                            .toList()
            );
        }

        if (donation.getPayments() != null) {
            dto.setDonationPaymentIds(
                    donation.getPayments().stream()
                            .map(payment -> payment.getId())
                            .toList()
            );
        }

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(Donation donation, DonationUpdateDTO dto) {

        if (dto.getDonationType() != null) {
            donation.setDonationType(dto.getDonationType());
        }

        if (dto.getDescription() != null) {
            donation.setDescription(dto.getDescription());
        }

        if (dto.getDonorId() != null) {
            Donor donor = new Donor();
            donor.setId(dto.getDonorId());
            donation.setDonor(donor);
        }
    }


    public List<DonationResponseDTO> toResponseList(List<Donation> donations) {
        return donations.stream()
                .map(this::toResponse)
                .toList();
    }
}