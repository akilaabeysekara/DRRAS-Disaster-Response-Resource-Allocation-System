package lk.ijse.drras.dto.operation.incidentcommand;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class IncidentCommandResponseDTO {

    private String id;

    private String commandName;

    private String commandCenterLocation;

    private Boolean active;

    private String disasterEventId;

    private String leadTeamId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private int taskCount;
    private int communicationCount;
}