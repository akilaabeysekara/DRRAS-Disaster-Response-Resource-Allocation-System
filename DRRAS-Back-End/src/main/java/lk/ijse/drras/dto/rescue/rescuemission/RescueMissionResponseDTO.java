package lk.ijse.drras.dto.rescue.rescuemission;

import lk.ijse.drras.enums.rescue.RescueStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RescueMissionResponseDTO {

    private String id;

    private RescueStatus status;

    private String notes;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private String rescueTeamId;

    private String vehicleId;

    private String locationId;

    private String operationTaskId;

    private int victimCount;
    private int updateCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}