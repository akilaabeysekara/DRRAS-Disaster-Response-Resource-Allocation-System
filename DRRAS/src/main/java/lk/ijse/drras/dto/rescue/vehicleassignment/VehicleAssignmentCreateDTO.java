package lk.ijse.drras.dto.rescue.vehicleassignment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.rescue.VehicleAssignmentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class VehicleAssignmentCreateDTO {

    @NotBlank(message = "Mission ID is required")
    private String missionId;

    @NotBlank(message = "Vehicle ID is required")
    private String vehicleId;

    @NotNull(message = "Assigned time is required")
    private LocalDateTime assignedAt;

    private LocalDateTime releasedAt;

    private LocalDateTime returnedAt;

    @NotNull(message = "Assignment status is required")
    private VehicleAssignmentStatus assignmentStatus;
}