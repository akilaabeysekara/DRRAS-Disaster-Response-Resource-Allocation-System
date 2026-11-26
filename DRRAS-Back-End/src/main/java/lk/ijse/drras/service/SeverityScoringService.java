package lk.ijse.drras.service;

import lk.ijse.drras.dto.ZoneRisk;
import lk.ijse.drras.enums.DisasterSeverity;
import lk.ijse.drras.enums.EmergencyType;
import lk.ijse.drras.enums.PriorityLevel;
import lk.ijse.drras.enums.VictimCondition;
import lk.ijse.drras.enums.VulnerabilityLevel;

public interface SeverityScoringService {

    double calculateSeverity(
            EmergencyType emergencyType,
            VictimCondition victimCondition,
            int numberOfPeople
    );

    PriorityLevel calculatePriority(double score);

    int disasterTypeWeight(EmergencyType emergencyType);

    /**
     * Zone risk is computed on read. Any missing input returns {@link ZoneRisk#unassessed()}.
     * score = 0.35·severity + 0.20·hazard + 0.25·population + 0.20·vulnerability, rounded to 2 decimals.
     */
    ZoneRisk assessZone(
            DisasterSeverity severity,
            EmergencyType disasterType,
            Integer affectedPopulation,
            VulnerabilityLevel vulnerabilityLevel
    );
}