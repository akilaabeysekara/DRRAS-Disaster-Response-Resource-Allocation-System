package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.OperationTaskStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class OperationTask extends BaseEntity {

    @Id
    private String id; // TSK00001

    private String taskName;

    private String description;

    @Enumerated(EnumType.STRING)
    private OperationTaskStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    private IncidentCommand incidentCommand;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam assignedTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterZone disasterZone;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    @OneToMany(mappedBy = "operationTask", fetch = FetchType.LAZY)
    private List<CommunicationLog> communications;
}