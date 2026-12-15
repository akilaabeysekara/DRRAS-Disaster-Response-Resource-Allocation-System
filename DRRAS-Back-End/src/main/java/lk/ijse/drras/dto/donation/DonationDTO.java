package lk.ijse.drras.dto.donation;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;

@Data
public class DonationDTO {

    private String id;

    @NotNull(message = "Donation type is required")
    private DonationType type;

    private DonationStatus status;

    @NotNull(message = "Donor ID is required")
    private String donorId;
}