package lk.ijse.drras.dto.shelter.shelter;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShelterCreateDTO {

    @NotBlank(message = "Shelter name is required")
    @Size(max = 150)
    private String shelterName;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    @Min(value = 0, message = "Occupancy cannot be negative")
    private Integer currentOccupancy;

    @NotBlank(message = "Contact number is required")
    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)\\d{7}$",
            message = "Invalid Sri Lankan phone number"
    )
    private String contactNumber;

    @NotNull(message = "Active status must be provided")
    private Boolean active;

    @NotBlank(message = "Evacuation plan ID is required")
    private String evacuationPlanId;

    @NotBlank(message = "Location ID is required")
    private String locationId;

    private String reliefCenterId;
}