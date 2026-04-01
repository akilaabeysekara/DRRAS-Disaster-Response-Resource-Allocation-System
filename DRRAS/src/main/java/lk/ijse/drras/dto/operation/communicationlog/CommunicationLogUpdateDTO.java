package lk.ijse.drras.dto.operation.communicationlog;

import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.operation.CommunicationChannel;
import lk.ijse.drras.enums.operation.CommunicationPriority;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommunicationLogUpdateDTO {

    @Size(max = 1000, message = "Message cannot exceed 1000 characters")
    private String message;

    private CommunicationChannel channel;

    private CommunicationPriority priority;

    private String senderTeamId;

    private String incidentCommandId;

    private String operationTaskId;

    private String rescueMissionId;
}