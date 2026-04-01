package lk.ijse.drras.entity.operation;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class IncidentCommand extends BaseEntity {

    @Id
    private String id;

    private String commandName;

    private String commandCenterLocation;

    private Boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterEvent disasterEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam leadTeam;

    @OneToMany(mappedBy = "incidentCommand", fetch = FetchType.LAZY)
    private List<OperationTask> tasks;

    @OneToMany(mappedBy = "incidentCommand", fetch = FetchType.LAZY)
    private List<CommunicationLog> communications;
}