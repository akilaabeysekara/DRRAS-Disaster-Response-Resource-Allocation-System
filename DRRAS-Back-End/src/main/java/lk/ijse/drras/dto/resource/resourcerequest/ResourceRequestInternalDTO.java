package lk.ijse.drras.dto.resource.resourcerequest;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceRequestInternalDTO {

    private String id;

    private Integer requestedQuantity;

    private String reason;

    private String resourceId;

    private String reliefCenterId;

    private String rescueTeamId;

    private String disasterZoneId;

    private String operationTaskId;

}