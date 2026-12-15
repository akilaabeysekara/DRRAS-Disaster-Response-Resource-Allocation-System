package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.ZoneRisk;
import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.enums.disaster.VulnerabilityLevel;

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