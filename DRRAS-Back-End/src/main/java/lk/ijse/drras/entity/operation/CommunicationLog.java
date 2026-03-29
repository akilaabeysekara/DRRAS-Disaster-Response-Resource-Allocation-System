package lk.ijse.drras.entity.operation;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.enums.operation.CommunicationChannel;
import lk.ijse.drras.enums.operation.CommunicationPriority;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CommunicationLog extends BaseEntity {

    @Id
    private String id;

    private String message;

    @Enumerated(EnumType.STRING)
    private CommunicationChannel channel; // RADIO, SMS, APP

    @Enumerated(EnumType.STRING)
    private CommunicationPriority priority; // LOW, NORMAL, URGENT

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam senderTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    private IncidentCommand incidentCommand;

    @ManyToOne(fetch = FetchType.LAZY)
    private OperationTask operationTask;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueMission rescueMission;
}
