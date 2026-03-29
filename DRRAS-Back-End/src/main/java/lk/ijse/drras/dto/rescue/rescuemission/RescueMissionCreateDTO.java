package lk.ijse.drras.dto.rescue.rescuemission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RescueMissionCreateDTO {

    @NotNull(message = "Status is required")
    private RescueStatus status;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    @NotBlank(message = "Rescue team ID is required")
    private String rescueTeamId;

    private String vehicleId;

    private String locationId;

    private String operationTaskId;
}