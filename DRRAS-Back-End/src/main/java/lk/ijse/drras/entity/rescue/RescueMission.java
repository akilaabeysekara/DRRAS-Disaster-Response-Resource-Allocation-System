package lk.ijse.drras.entity.rescue;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Table(indexes = {
        @Index(name="idx_mission_team", columnList="rescueTeam_id"),
        @Index(name="idx_mission_status", columnList="status")
})
public class RescueMission extends BaseEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private RescueStatus status;

    private String notes;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private RescueTeam rescueTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueVehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    @ManyToOne(fetch = FetchType.LAZY)
    private OperationTask operationTask;

    @OneToMany(mappedBy = "rescueMission", fetch = FetchType.LAZY)
    private List<MissionVictim> missionVictims;

    @OneToMany(mappedBy = "rescueMission", fetch = FetchType.LAZY)
    private List<RescueUpdate> updates;

    @OneToMany(mappedBy = "rescueMission", fetch = FetchType.LAZY)
    private List<VictimRescueRecord> victimRecords;

    @OneToMany(mappedBy = "mission", fetch = FetchType.LAZY)
    private List<VehicleAssignment> vehicleAssignments;
}