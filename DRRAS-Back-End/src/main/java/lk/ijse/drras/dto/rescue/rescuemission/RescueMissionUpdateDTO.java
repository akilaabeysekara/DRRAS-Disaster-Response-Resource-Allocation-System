package lk.ijse.drras.dto.rescue.rescuemission;

import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RescueMissionUpdateDTO {

    private RescueStatus status;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private String rescueTeamId;

    private String vehicleId;

    private String locationId;

    private String operationTaskId;
}