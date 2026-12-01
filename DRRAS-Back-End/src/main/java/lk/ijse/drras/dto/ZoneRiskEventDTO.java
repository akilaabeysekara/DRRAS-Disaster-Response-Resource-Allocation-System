package lk.ijse.drras.dto;

import lk.ijse.drras.enums.RiskLevel;
import lk.ijse.drras.enums.ZoneRiskSource;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ZoneRiskEventDTO {

    private UUID id;
    private RiskLevel previousLevel;
    private RiskLevel newLevel;
    private Double calculatedScore;
    private Double overrideScore;
    private ZoneRiskSource source;
    private String reason;
    private UUID actorId;
    private LocalDateTime createdAt;
}
