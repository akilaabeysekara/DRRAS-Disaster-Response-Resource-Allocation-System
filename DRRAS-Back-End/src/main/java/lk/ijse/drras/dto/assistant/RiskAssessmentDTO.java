package lk.ijse.drras.dto.assistant;

import lk.ijse.drras.enums.disaster.RiskLevel;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class RiskAssessmentDTO {

    private UUID zoneId;
    private String zoneName;
    private UUID disasterEventId;
    private String district;
    private String disasterTypeName;
    private String disasterStatusName;
    private LocalDateTime disasterStartTime;
    private LocalDateTime zoneUpdatedAt;
    private Double calculatedScore;
    private RiskLevel calculatedLevel;
    private RiskLevel effectiveLevel;
    private boolean riskOverridden;
    private String overrideReason;
    private String weatherNote;
    private List<DecisionFactorDTO> reasons = new ArrayList<>();
    private List<String> evidenceIds = new ArrayList<>();
    private List<String> limitations = new ArrayList<>();
}
