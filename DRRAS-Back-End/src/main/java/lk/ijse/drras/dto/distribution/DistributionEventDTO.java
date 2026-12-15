package lk.ijse.drras.dto.distribution;

import lk.ijse.drras.enums.distribution.AcknowledgementType;
import lk.ijse.drras.enums.distribution.DistributionEventType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class DistributionEventDTO {

    private String id;
    private DistributionEventType eventType;
    private String message;
    private String distributionId;
    private UUID actorId;
    private AcknowledgementType acknowledgement;
    private String acknowledgementReason;
    private LocalDateTime createdAt;
}
