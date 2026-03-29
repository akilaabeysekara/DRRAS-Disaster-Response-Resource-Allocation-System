package lk.ijse.drras.dto.shelter.shelter;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShelterUpdateDTO {

    @NotBlank(message = "Shelter ID is required")
    private String id;

    @Size(max = 150)
    private String shelterName;

    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    @Min(value = 0, message = "Occupancy cannot be negative")
    private Integer currentOccupancy;

    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)\\d{7}$",
            message = "Invalid Sri Lankan phone number"
    )
    private String contactNumber;

    private Boolean active;

    private String evacuationPlanId;

    private String locationId;

    private String reliefCenterId;
}