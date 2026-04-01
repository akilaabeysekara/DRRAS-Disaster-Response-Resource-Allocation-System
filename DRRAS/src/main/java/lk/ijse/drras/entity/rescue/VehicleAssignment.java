package lk.ijse.drras.entity.rescue;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.enums.rescue.VehicleAssignmentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class VehicleAssignment extends BaseEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueMission mission;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueVehicle vehicle;

    private LocalDateTime assignedAt;
    private LocalDateTime releasedAt;
    private LocalDateTime returnedAt;



    @Enumerated(EnumType.STRING)
    private VehicleAssignmentStatus assignmentStatus; // ACTIVE, COMPLETED
}
