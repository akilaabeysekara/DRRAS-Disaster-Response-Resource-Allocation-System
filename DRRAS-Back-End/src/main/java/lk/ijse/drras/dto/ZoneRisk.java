package lk.ijse.drras.dto;

import lk.ijse.drras.enums.RiskLevel;

public record ZoneRisk(Double score, RiskLevel level) {

    public static ZoneRisk unassessed() {
        return new ZoneRisk(null, RiskLevel.UNASSESSED);
    }
}
