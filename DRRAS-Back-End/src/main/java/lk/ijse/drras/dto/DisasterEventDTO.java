package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.EmergencyType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DisasterEventDTO {

    private String id;

    @NotNull(message = "Disaster type is required")
    private EmergencyType disasterType;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "Active status is required")
    private Boolean active;

    @NotNull(message = "Location is required")
    private String locationId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}