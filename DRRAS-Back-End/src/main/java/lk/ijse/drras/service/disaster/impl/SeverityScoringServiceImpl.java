package lk.ijse.drras.service.disaster.impl;

import lk.ijse.drras.dto.disaster.ZoneRisk;
import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.enums.disaster.VulnerabilityLevel;
import lk.ijse.drras.service.disaster.SeverityScoringService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class SeverityScoringServiceImpl implements SeverityScoringService {

    private static final double MAX_DISASTER_TYPE_WEIGHT = 35;

    @Override
    public double calculateSeverity(
            EmergencyType emergencyType,
            VictimCondition victimCondition,
            int numberOfPeople
    ) {

        double score = 0;

        switch (victimCondition) {
            case STABLE -> score += 10;
            case INJURED -> score += 25;
            case CRITICAL -> score += 40;
            case DECEASED -> score += 50;
        }

        if (numberOfPeople >= 20) score += 30;
        else if (numberOfPeople >= 10) score += 20;
        else if (numberOfPeople >= 5) score += 10;
        else score += 5;

        score += disasterTypeWeight(emergencyType);

        return Math.min(score, 100);
    }

    @Override
    public PriorityLevel calculatePriority(double score) {
        if (score >= 80) {
            return PriorityLevel.CRITICAL;
        }
        if (score >= 60) {
            return PriorityLevel.HIGH;
        }
        if (score >= 40) {
            return PriorityLevel.MEDIUM;
        }
        return PriorityLevel.LOW;
    }

    @Override
    public int disasterTypeWeight(EmergencyType emergencyType) {
        return switch (emergencyType) {
            case EARTHQUAKE -> 30;
            case TSUNAMI -> 35;
            case FLOOD -> 20;
            case FIRE -> 25;
            case LANDSLIDE -> 28;
            case STORM -> 22;
            case OTHER -> 15;
        };
    }

    @Override
    public ZoneRisk assessZone(
            DisasterSeverity severity,
            EmergencyType disasterType,
            Integer affectedPopulation,
            VulnerabilityLevel vulnerabilityLevel
    ) {
        if (severity == null || disasterType == null || affectedPopulation == null || vulnerabilityLevel == null) {
            return ZoneRisk.unassessed();
        }
        if (affectedPopulation < 0) {
            return ZoneRisk.unassessed();
        }

        double hazard = disasterTypeWeight(disasterType) * 100.0 / MAX_DISASTER_TYPE_WEIGHT;
        double raw = (0.35 * severity.riskPoints())
                + (0.20 * hazard)
                + (0.25 * populationPoints(affectedPopulation))
                + (0.20 * vulnerabilityLevel.riskPoints());
        double score = BigDecimal.valueOf(Math.min(raw, 100))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
        return new ZoneRisk(score, riskLevel(score));
    }

    private static int populationPoints(int population) {
        if (population < 100) {
            return 20;
        }
        if (population < 1_000) {
            return 40;
        }
        if (population < 10_000) {
            return 70;
        }
        return 100;
    }

    private static RiskLevel riskLevel(double score) {
        if (score >= 80) {
            return RiskLevel.CRITICAL;
        }
        if (score >= 60) {
            return RiskLevel.HIGH;
        }
        if (score >= 40) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }
}
