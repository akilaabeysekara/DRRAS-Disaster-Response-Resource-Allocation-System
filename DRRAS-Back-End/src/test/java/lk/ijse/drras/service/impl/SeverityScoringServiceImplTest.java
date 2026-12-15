package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.disaster.impl.SeverityScoringServiceImpl;


import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.enums.disaster.VulnerabilityLevel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SeverityScoringServiceImplTest {

    private final SeverityScoringServiceImpl scoring = new SeverityScoringServiceImpl();

    @Test
    void victimScoresKeepTheExistingWeights() {
        assertThat(scoring.disasterTypeWeight(EmergencyType.TSUNAMI)).isEqualTo(35);
        assertThat(scoring.calculateSeverity(EmergencyType.OTHER, VictimCondition.STABLE, 1)).isEqualTo(30);
        assertThat(scoring.calculateSeverity(EmergencyType.FLOOD, VictimCondition.INJURED, 5)).isEqualTo(55);
        assertThat(scoring.calculateSeverity(EmergencyType.TSUNAMI, VictimCondition.CRITICAL, 20)).isEqualTo(100);
        assertThat(scoring.calculatePriority(80)).isEqualTo(PriorityLevel.CRITICAL);
        assertThat(scoring.calculatePriority(60)).isEqualTo(PriorityLevel.HIGH);
        assertThat(scoring.calculatePriority(40)).isEqualTo(PriorityLevel.MEDIUM);
        assertThat(scoring.calculatePriority(39)).isEqualTo(PriorityLevel.LOW);
    }

    @Test
    void zoneRiskStaysUnassessedUntilEveryInputIsPresent() {
        assertThat(scoring.assessZone(null, EmergencyType.FLOOD, 10, VulnerabilityLevel.LOW).level())
                .isEqualTo(RiskLevel.UNASSESSED);
        assertThat(scoring.assessZone(DisasterSeverity.LOW, EmergencyType.FLOOD, null, VulnerabilityLevel.LOW).score())
                .isNull();
        assertThat(scoring.assessZone(DisasterSeverity.LOW, null, 10, VulnerabilityLevel.LOW).level())
                .isEqualTo(RiskLevel.UNASSESSED);
        assertThat(scoring.assessZone(DisasterSeverity.LOW, EmergencyType.FLOOD, 10, null).level())
                .isEqualTo(RiskLevel.UNASSESSED);
    }

    @Test
    void zoneRiskUsesSeverityHazardPopulationAndVulnerability() {
        var risk = scoring.assessZone(DisasterSeverity.MEDIUM, EmergencyType.TSUNAMI, 1_000, VulnerabilityLevel.MEDIUM);

        assertThat(risk.score()).isEqualTo(70.5);
        assertThat(risk.level()).isEqualTo(RiskLevel.HIGH);

        var low = scoring.assessZone(DisasterSeverity.LOW, EmergencyType.OTHER, 0, VulnerabilityLevel.LOW);
        assertThat(low.score()).isEqualTo(30.07);
        assertThat(low.level()).isEqualTo(RiskLevel.LOW);
    }
}
