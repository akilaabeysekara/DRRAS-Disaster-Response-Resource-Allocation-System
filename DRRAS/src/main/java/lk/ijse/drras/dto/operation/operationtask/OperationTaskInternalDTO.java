package lk.ijse.drras.dto.operation.operationtask;

import lk.ijse.drras.enums.operation.OperationTaskStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OperationTaskInternalDTO {

    private String id;

    private String taskName;

    private String description;

    private OperationTaskStatus status;

    private String incidentCommandId;

    private String assignedTeamId;

    private String disasterZoneId;

    private String locationId;
}