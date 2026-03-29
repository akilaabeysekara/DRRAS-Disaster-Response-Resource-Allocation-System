package lk.ijse.drras.dto.disaster.riskassessment;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RiskAssessmentUpdateDTO {

    @NotBlank(message = "RiskAssessment ID is required")
    private String id;

    @DecimalMin(value = "0.0", message = "Risk score cannot be negative")
    private Double riskScore;

    private RiskLevel riskLevel;

    @Min(value = 0, message = "Affected population cannot be negative")
    private Integer affectedPopulation;

    @Min(value = 0, message = "Victim requests cannot be negative")
    private Integer victimRequests;

    @Min(value = 0, message = "Available resources cannot be negative")
    private Integer availableResources;

    @Size(max = 500, message = "Assessment notes cannot exceed 500 characters")
    private String assessmentNotes;
}