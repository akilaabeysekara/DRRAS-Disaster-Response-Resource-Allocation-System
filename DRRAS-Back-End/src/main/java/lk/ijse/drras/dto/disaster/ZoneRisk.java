package lk.ijse.drras.dto.disaster;

import lk.ijse.drras.enums.disaster.RiskLevel;

public record ZoneRisk(Double score, RiskLevel level) {

    public static ZoneRisk unassessed() {
        return new ZoneRisk(null, RiskLevel.UNASSESSED);
    }
}
