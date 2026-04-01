package lk.ijse.drras.dto.operation.operationtask;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.operation.OperationTaskStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OperationTaskCreateDTO {

    @NotBlank(message = "Task name is required")
    @Size(max = 150, message = "Task name must not exceed 150 characters")
    private String taskName;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotNull(message = "Task status is required")
    private OperationTaskStatus status;

    @NotBlank(message = "Incident Command ID is required")
    private String incidentCommandId;

    private String assignedTeamId;

    private String disasterZoneId;

    private String locationId;
}