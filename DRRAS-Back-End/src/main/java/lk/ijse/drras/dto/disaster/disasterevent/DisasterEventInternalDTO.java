package lk.ijse.drras.dto.disaster.disasterevent;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisasterEventInternalDTO {

    private String id;

    @NotNull
    private EmergencyType disasterType;

    @NotNull
    private String locationId;

    private String description;

    @NotNull
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Boolean isActive;
}