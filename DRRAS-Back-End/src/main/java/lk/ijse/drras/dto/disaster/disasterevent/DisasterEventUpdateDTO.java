package lk.ijse.drras.dto.disaster.disasterevent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisasterEventUpdateDTO {

    @NotBlank
    private String id;

    @NotNull
    private EmergencyType disasterType;

    @NotBlank
    private String description;

    @NotBlank
    private String locationId;

    @NotNull
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @NotNull
    private Boolean isActive;
}