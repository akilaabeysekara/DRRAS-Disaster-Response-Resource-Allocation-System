package lk.ijse.drras.dto.disaster.disasterevent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisasterEventUpdateDTO {

    @NotBlank(message = "ID is required")
    @Size(max = 50, message = "ID must not exceed 50 characters")
    private String id;

    @NotNull(message = "Disaster type is required")
    private EmergencyType disasterType;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @NotBlank(message = "Location ID is required")
    @Size(max = 50, message = "Location ID must not exceed 50 characters")
    private String locationId;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @NotNull(message = "Active status is required")
    private Boolean isActive;
}