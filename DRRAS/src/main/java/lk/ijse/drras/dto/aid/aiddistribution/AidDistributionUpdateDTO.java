package lk.ijse.drras.dto.aid.aiddistribution;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AidDistributionUpdateDTO {

    @Min(value = 1, message = "Package count must be at least 1")
    private Integer packageCount;

    private String locationId;

    private String recipientId;

    private String aidPackageId;

    private String rescueTeamId;

    private String reliefCenterId;
}