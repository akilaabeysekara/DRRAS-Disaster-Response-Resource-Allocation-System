package lk.ijse.drras.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShelterDTO {

    private String id;

    @NotBlank(message = "Shelter name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotNull(message = "Capacity is required")
    @PositiveOrZero(message = "Capacity must be zero or positive")
    private Integer capacity;

    @NotNull(message = "Current occupancy is required")
    @PositiveOrZero(message = "Current occupancy must be zero or positive")
    private Integer currentOccupancy;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    private String contactNumber;

    @NotNull(message = "Location is required")
    private String locationId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}