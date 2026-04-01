package lk.ijse.drras.dto.aid.donation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.aid.DonationType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DonationCreateDTO {

    @NotNull(message = "Donation type is required")
    private DonationType donationType;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Donor ID is required")
    private String donorId;

    private List<String> donationItemIds;

    private List<String> donationPaymentIds;
}