package lk.ijse.drras.dto.aid.donationitem;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonationItemInternalDTO {

    private String id;

    @NotNull
    @Min(1)
    private Integer quantity;

    private String unit;

    @NotNull
    private String donationId;

    @NotNull
    private String resourceId;

}