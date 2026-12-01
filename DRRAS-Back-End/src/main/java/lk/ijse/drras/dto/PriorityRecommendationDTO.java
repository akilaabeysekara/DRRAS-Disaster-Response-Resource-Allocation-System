package lk.ijse.drras.dto;

import lk.ijse.drras.enums.AssistanceType;
import lk.ijse.drras.enums.EmergencyType;
import lk.ijse.drras.enums.LocationAccuracy;
import lk.ijse.drras.enums.PriorityLevel;
import lk.ijse.drras.enums.VictimCondition;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class PriorityRecommendationDTO {

    private UUID victimRequestId;
    private PriorityLevel priorityLevel;
    private Double severityScore;
    private VictimCondition condition;
    private Integer numberOfPeople;
    private EmergencyType emergencyType;
    private AssistanceType assistanceType;
    private LocationAccuracy locationAccuracy;
    private String district;
    private List<DecisionFactorDTO> reasons = new ArrayList<>();
    private List<String> evidenceIds = new ArrayList<>();
    private List<String> limitations = new ArrayList<>();
}
