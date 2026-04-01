package lk.ijse.drras.dto.operation.communicationlog;

import lk.ijse.drras.enums.operation.CommunicationChannel;
import lk.ijse.drras.enums.operation.CommunicationPriority;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CommunicationLogResponseDTO {

    private String id;

    private String message;

    private CommunicationChannel channel;

    private CommunicationPriority priority;

    private String senderTeamId;

    private String incidentCommandId;

    private String operationTaskId;

    private String rescueMissionId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}