package lk.ijse.drras.dto.aid.reliefcenter;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReliefCenterUpdateDTO {

    @NotBlank(message = "Center name is required")
    @Size(max = 100, message = "Center name cannot exceed 100 characters")
    private String centerName;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 100000, message = "Capacity value is too large")
    private Integer capacity;

    @NotBlank(message = "Contact number is required")
    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)\\d{7}$",
            message = "Invalid Sri Lankan phone number"
    )
    private String contactNumber;

    @NotBlank(message = "Location ID is required")
    private String locationId;
}