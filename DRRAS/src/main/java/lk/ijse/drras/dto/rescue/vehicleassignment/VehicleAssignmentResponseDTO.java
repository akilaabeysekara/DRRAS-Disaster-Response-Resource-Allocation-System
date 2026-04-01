package lk.ijse.drras.dto.rescue.vehicleassignment;

import lk.ijse.drras.enums.rescue.VehicleAssignmentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class VehicleAssignmentResponseDTO {

    private String id;

    private String missionId;

    private String vehicleId;

    private LocalDateTime assignedAt;

    private LocalDateTime releasedAt;

    private LocalDateTime returnedAt;

    private VehicleAssignmentStatus assignmentStatus;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}