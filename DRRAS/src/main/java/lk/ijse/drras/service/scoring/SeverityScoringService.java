package lk.ijse.drras.service.scoring;

import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.disaster.PriorityLevel;
import lk.ijse.drras.enums.rescue.VictimCondition;

public interface SeverityScoringService {

    double calculateSeverity(
            EmergencyType emergencyType,
            VictimCondition victimCondition,
            int numberOfPeople
    );

    PriorityLevel calculatePriority(double score);
}