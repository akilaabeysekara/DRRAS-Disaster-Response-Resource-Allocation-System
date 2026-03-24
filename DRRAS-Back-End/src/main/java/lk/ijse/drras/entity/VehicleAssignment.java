package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.VehicleAssignmentStatus;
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

    private LocalDateTime releasedAt;
    private LocalDateTime assignedAt;
    private LocalDateTime returnedAt;



    @Enumerated(EnumType.STRING)
    private VehicleAssignmentStatus assignmentStatus; // ACTIVE, COMPLETED
}
