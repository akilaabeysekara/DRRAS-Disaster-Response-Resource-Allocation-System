package lk.ijse.drras.dto.rescue.vehicleassignment;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.rescue.VehicleAssignmentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class VehicleAssignmentUpdateDTO {

    private LocalDateTime assignedAt;

    private LocalDateTime releasedAt;

    private LocalDateTime returnedAt;

    @NotNull(message = "Assignment status is required")
    private VehicleAssignmentStatus assignmentStatus;
}