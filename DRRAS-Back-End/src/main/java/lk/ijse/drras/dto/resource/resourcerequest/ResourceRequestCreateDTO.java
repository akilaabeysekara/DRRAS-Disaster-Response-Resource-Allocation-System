package lk.ijse.drras.dto.resource.resourcerequest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceRequestCreateDTO {

    @NotNull(message = "Requested quantity is required")
    @Min(value = 1, message = "Requested quantity must be at least 1")
    private Integer requestedQuantity;

    @NotBlank(message = "Reason is required")
    private String reason;

    @NotBlank(message = "Resource ID is required")
    private String resourceId;

    private String reliefCenterId;

    private String rescueTeamId;

    private String disasterZoneId;

    private String operationTaskId;

}