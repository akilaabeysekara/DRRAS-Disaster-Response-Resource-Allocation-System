package lk.ijse.drras.dto.shelter.shelter;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShelterInternalDTO {

    @NotBlank(message = "Shelter ID cannot be empty")
    private String id;

    @NotBlank(message = "Shelter name is required")
    @Size(max = 150, message = "Shelter name cannot exceed 150 characters")
    private String shelterName;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    @NotNull(message = "Current occupancy is required")
    @Min(value = 0, message = "Occupancy cannot be negative")
    private Integer currentOccupancy;

    @NotBlank(message = "Contact number is required")
    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)\\d{7}$",
            message = "Invalid Sri Lankan phone number"
    )
    private String contactNumber;

    @NotNull(message = "Active status is required")
    private Boolean active;

    private String evacuationPlanId;

    private String locationId;

    private String reliefCenterId;
}