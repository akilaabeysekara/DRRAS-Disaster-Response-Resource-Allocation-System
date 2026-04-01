package lk.ijse.drras.dto.aid.donationitem;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonationItemCreateDTO {

    @NotBlank(message = "Donation item ID is required")
    private String id;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private Integer quantity;

    @NotBlank(message = "Unit is required")
    private String unit;

    @NotBlank(message = "Donation ID is required")
    private String donationId;

    @NotBlank(message = "Resource ID is required")
    private String resourceId;

}