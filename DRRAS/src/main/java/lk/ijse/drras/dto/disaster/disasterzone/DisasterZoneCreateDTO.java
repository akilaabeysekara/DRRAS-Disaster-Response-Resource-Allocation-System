package lk.ijse.drras.dto.disaster.disasterzone;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DisasterZoneCreateDTO {

    @NotBlank(message = "Zone name is required")
    @Size(max = 150, message = "Zone name cannot exceed 150 characters")
    private String zoneName;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotBlank(message = "Disaster event ID is required")
    private String disasterEventId;

    @NotBlank(message = "Location ID is required")
    private String locationId;

}