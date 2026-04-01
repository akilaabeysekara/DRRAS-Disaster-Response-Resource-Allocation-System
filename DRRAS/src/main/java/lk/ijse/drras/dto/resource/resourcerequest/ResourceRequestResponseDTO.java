package lk.ijse.drras.dto.resource.resourcerequest;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ResourceRequestResponseDTO {

    private String id;

    private Integer requestedQuantity;

    private String reason;

    private String resourceId;

    private String reliefCenterId;

    private String rescueTeamId;

    private String disasterZoneId;

    private String operationTaskId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}