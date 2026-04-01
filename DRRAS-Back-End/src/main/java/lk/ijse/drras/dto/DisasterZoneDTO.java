package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DisasterZoneDTO {

    private String id;

    @NotBlank(message = "Zone name is required")
    private String zoneName;

    @NotNull(message = "Disaster event is required")
    private String disasterEventId;

    @NotNull(message = "Location is required")
    private String locationId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
