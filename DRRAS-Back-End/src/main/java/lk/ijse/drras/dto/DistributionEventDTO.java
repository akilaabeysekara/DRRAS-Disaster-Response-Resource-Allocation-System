package lk.ijse.drras.dto;

import lk.ijse.drras.enums.AcknowledgementType;
import lk.ijse.drras.enums.DistributionEventType;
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
