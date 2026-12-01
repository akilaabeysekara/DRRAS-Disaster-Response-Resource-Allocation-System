package lk.ijse.drras.dto;

import lk.ijse.drras.enums.DonationStatus;
import lk.ijse.drras.enums.DonationType;
import lombok.Data;

@Data
public class PublicDonationDTO {

    private String id;
    private DonationType type;
    private DonationStatus status;

    public static PublicDonationDTO from(DonationDTO donation) {
        PublicDonationDTO dto = new PublicDonationDTO();
        dto.setId(donation.getId());
        dto.setType(donation.getType());
        dto.setStatus(donation.getStatus());
        return dto;
    }
}
