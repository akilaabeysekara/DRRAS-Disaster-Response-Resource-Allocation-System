package lk.ijse.drras.dto.operation.incidentcommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IncidentCommandUpdateDTO {

    @NotBlank(message = "Incident command ID is required")
    private String id;

    @NotBlank(message = "Command name is required")
    private String commandName;

    @NotBlank(message = "Command center location is required")
    private String commandCenterLocation;

    @NotNull(message = "Active status must be specified")
    private Boolean active;

    @NotBlank(message = "Disaster event ID is required")
    private String disasterEventId;

    @NotBlank(message = "Lead rescue team ID is required")
    private String leadTeamId;
}