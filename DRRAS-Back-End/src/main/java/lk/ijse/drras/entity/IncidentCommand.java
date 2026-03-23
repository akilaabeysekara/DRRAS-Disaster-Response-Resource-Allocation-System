package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class IncidentCommand extends BaseEntity {

    @Id
    private String id; // ICM00001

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