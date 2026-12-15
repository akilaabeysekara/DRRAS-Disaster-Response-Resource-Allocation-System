package lk.ijse.drras.dto.assistant;

import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.VictimCondition;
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
