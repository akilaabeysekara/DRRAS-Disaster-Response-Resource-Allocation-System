package lk.ijse.drras.dto;

import lk.ijse.drras.enums.DistributionEventType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DistributionEventDTO {

    private String id;
    private DistributionEventType eventType;
    private String message;
    private String distributionId;
    private LocalDateTime createdAt;
}
