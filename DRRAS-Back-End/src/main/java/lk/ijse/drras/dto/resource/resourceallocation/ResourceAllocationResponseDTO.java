package lk.ijse.drras.dto.resource.resourceallocation;

import lk.ijse.drras.enums.resource.AllocationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ResourceAllocationResponseDTO {

    private String id;

    private String resourceRequestId;

    private String operationTaskId;

    private String riskAssessmentId;

    private String resourceId;

    private String rescueTeamId;

    private String reliefCenterId;

    private String supplyRouteId;

    private Integer allocatedQuantity;

    private AllocationStatus status;

    private LocalDateTime allocatedAt;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}