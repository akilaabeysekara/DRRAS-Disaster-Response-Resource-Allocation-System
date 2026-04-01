package lk.ijse.drras.dto.rescue.missionvictim;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.rescue.RescuedVictimCondition;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MissionVictimCreateDTO {

    @NotBlank(message = "Rescue mission ID is required")
    @Pattern(regexp = "^RMS\\d{5}$", message = "Invalid rescue mission ID format")
    private String rescueMissionId;

    @NotBlank(message = "Victim request ID is required")
    @Pattern(regexp = "^VCR\\d{5}$", message = "Invalid victim request ID format")
    private String victimRequestId;

    @NotNull(message = "Rescue status is required")
    private RescuedVictimCondition rescueStatus;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}