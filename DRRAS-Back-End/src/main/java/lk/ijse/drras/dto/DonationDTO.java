package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lk.ijse.drras.enums.DonationType;

@Data
public class DonationDTO {

    private String id;

    @NotNull(message = "Donation type is required")
    private DonationType type;

    @NotNull(message = "Donor ID is required")
    private String donorId;
}