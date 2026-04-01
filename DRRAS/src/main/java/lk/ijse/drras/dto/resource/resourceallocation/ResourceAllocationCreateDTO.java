package lk.ijse.drras.dto.resource.resourceallocation;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.resource.AllocationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ResourceAllocationCreateDTO {

    @NotBlank(message = "Resource request ID is required")
    private String resourceRequestId;

    @NotBlank(message = "Operation task ID is required")
    private String operationTaskId;

    private String riskAssessmentId;

    @NotBlank(message = "Resource ID is required")
    private String resourceId;

    @NotBlank(message = "Rescue team ID is required")
    private String rescueTeamId;

    private String reliefCenterId;

    private String supplyRouteId;

    @NotNull(message = "Allocated quantity is required")
    @Min(value = 1, message = "Allocated quantity must be at least 1")
    private Integer allocatedQuantity;

    @NotNull(message = "Allocation status is required")
    private AllocationStatus status;

    private LocalDateTime allocatedAt;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}