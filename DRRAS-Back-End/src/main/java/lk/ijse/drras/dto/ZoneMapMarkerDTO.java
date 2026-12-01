package lk.ijse.drras.dto;

import lk.ijse.drras.enums.RiskLevel;
import lombok.Data;

import java.util.UUID;

@Data
public class ZoneMapMarkerDTO {

    private UUID id;
    private String zoneName;
    private UUID disasterEventId;
    private Double latitude;
    private Double longitude;
    private String boundaryGeoJson;
    private RiskLevel calculatedRiskLevel;
    private RiskLevel effectiveRiskLevel;
    private boolean riskOverridden;
}
