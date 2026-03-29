package lk.ijse.drras.service.scoring.impl;

import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.disaster.PriorityLevel;
import lk.ijse.drras.enums.rescue.VictimCondition;
import lk.ijse.drras.service.scoring.SeverityScoringService;
import org.springframework.stereotype.Service;

@Service
public class SeverityScoringServiceImpl implements SeverityScoringService {

    @Override
    public double calculateSeverity(
            EmergencyType emergencyType,
            VictimCondition victimCondition,
            int numberOfPeople
    ) {

        double score = 0;

        // victim condition
        switch (victimCondition) {

            case STABLE -> score += 10;
            case INJURED -> score += 25;
            case CRITICAL -> score += 40;
            case DECEASED -> score += 50;
        }

        // number of people
        if (numberOfPeople >= 20) score += 30;
        else if (numberOfPeople >= 10) score += 20;
        else if (numberOfPeople >= 5) score += 10;
        else score += 5;

        // emergency type
        switch (emergencyType) {

            case EARTHQUAKE -> score += 30;
            case TSUNAMI -> score += 35;
            case FLOOD -> score += 20;
            case FIRE -> score += 25;
            case LANDSLIDE -> score += 28;
            case STORM -> score += 22;
            case OTHER -> score += 15;
        }

        return Math.min(score, 100);
    }

    @Override
    public PriorityLevel calculatePriority(double score) {

        if (score >= 80)
            return PriorityLevel.CRITICAL;

        if (score >= 60)
            return PriorityLevel.HIGH;

        if (score >= 40)
            return PriorityLevel.MEDIUM;

        return PriorityLevel.LOW;
    }
}