package lk.ijse.drras.dto.operation.communicationlog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.operation.CommunicationChannel;
import lk.ijse.drras.enums.operation.CommunicationPriority;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommunicationLogCreateDTO {

    @NotBlank(message = "Message cannot be empty")
    @Size(max = 1000, message = "Message cannot exceed 1000 characters")
    private String message;

    @NotNull(message = "Communication channel is required")
    private CommunicationChannel channel;

    @NotNull(message = "Communication priority is required")
    private CommunicationPriority priority;

    @NotBlank(message = "Sender team ID is required")
    private String senderTeamId;

    private String incidentCommandId;

    private String operationTaskId;

    private String rescueMissionId;
}