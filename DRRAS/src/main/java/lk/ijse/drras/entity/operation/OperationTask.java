package lk.ijse.drras.entity.operation;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.enums.operation.OperationTaskStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class OperationTask extends BaseEntity {

    @Id
    private String id;

    private String taskName;

    private String description;

    @Enumerated(EnumType.STRING)
    private OperationTaskStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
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