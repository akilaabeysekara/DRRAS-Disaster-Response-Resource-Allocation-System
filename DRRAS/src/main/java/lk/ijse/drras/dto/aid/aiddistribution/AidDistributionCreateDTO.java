package lk.ijse.drras.dto.aid.aiddistribution;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AidDistributionCreateDTO {

    @NotNull(message = "Package count is required")
    @Min(value = 1, message = "Package count must be at least 1")
    private Integer packageCount;

    @NotBlank(message = "Location ID is required")
    private String locationId;

    @NotBlank(message = "Recipient ID is required")
    private String recipientId;

    @NotBlank(message = "Aid Package ID is required")
    private String aidPackageId;

    @NotBlank(message = "Rescue Team ID is required")
    private String rescueTeamId;

    @NotBlank(message = "Relief Center ID is required")
    private String reliefCenterId;
}