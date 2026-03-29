package lk.ijse.drras.dto.operation.incidentcommand;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IncidentCommandInternalDTO {

    private String id;

    private String commandName;

    private String commandCenterLocation;

    private Boolean active;

    private String disasterEventId;

    private String leadTeamId;
}