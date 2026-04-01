package lk.ijse.drras.dto.operation.communicationlog;

import lk.ijse.drras.enums.operation.CommunicationChannel;
import lk.ijse.drras.enums.operation.CommunicationPriority;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommunicationLogInternalDTO {

    private String id;

    private String message;

    private CommunicationChannel channel;

    private CommunicationPriority priority;

    private String senderTeamId;

    private String incidentCommandId;

    private String operationTaskId;

    private String rescueMissionId;
}