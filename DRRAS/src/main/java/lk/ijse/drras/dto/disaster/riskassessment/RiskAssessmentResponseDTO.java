package lk.ijse.drras.dto.disaster.riskassessment;

import lk.ijse.drras.enums.disaster.RiskLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RiskAssessmentResponseDTO {

    private String id;

    private String disasterEventId;

    private String locationId;

    private Double riskScore;

    private RiskLevel riskLevel;

    private Integer affectedPopulation;

    private Integer victimRequests;

    private Integer availableResources;

    private String assessmentNotes;

    private String createdAt;

    private String updatedAt;
}