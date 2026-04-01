package lk.ijse.drras.dto.disaster.disasterevent;

import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisasterEventResponseDTO {

    private String id;

    private EmergencyType disasterType;

    private String description;

    private String locationId;

    private String locationName;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}