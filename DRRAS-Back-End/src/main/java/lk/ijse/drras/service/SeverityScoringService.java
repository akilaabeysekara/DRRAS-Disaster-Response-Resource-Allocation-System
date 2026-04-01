package lk.ijse.drras.service;

import lk.ijse.drras.enums.EmergencyType;
import lk.ijse.drras.enums.PriorityLevel;
import lk.ijse.drras.enums.VictimCondition;

public interface SeverityScoringService {

    double calculateSeverity(
            EmergencyType emergencyType,
            VictimCondition victimCondition,
            int numberOfPeople
    );

    PriorityLevel calculatePriority(double score);
}