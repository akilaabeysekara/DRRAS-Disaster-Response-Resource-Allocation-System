package lk.ijse.drras.dto.aid.donation;

import jakarta.validation.constraints.NotBlank;
import lk.ijse.drras.enums.aid.DonationType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DonationUpdateDTO {

    @NotBlank(message = "Donation ID is required")
    private String id;

    private DonationType donationType;

    private String description;

    private String donorId;

    private List<String> donationItemIds;

    private List<String> donationPaymentIds;
}