package lk.ijse.drras.dto.distribution;

import lk.ijse.drras.enums.distribution.HandoverReason;
import lombok.Data;

@Data
public class DistributionLineDTO {

    private String id;
    private String distributionId;
    private String reservationId;
    private String resourceId;
    private String resourceName;
    private Integer plannedQuantity;
    private Integer deliveredQuantity;
    private Integer returnedQuantity;
    private Integer writtenOffQuantity;
    private HandoverReason reason;
}
