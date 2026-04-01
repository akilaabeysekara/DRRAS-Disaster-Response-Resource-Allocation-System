package lk.ijse.drras.dto.disaster.riskassessment;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RiskAssessmentCreateDTO {

    @NotBlank(message = "Disaster Event ID is required")
    private String disasterEventId;

    @NotBlank(message = "Location ID is required")
    private String locationId;

    @NotNull(message = "Risk score is required")
    @DecimalMin(value = "0.0", message = "Risk score cannot be negative")
    private Double riskScore;

    @NotNull(message = "Risk level is required")
    private RiskLevel riskLevel;

    @NotNull(message = "Affected population is required")
    @Min(value = 0, message = "Affected population cannot be negative")
    private Integer affectedPopulation;

    @NotNull(message = "Victim requests count is required")
    @Min(value = 0, message = "Victim requests cannot be negative")
    private Integer victimRequests;

    @NotNull(message = "Available resources count is required")
    @Min(value = 0, message = "Available resources cannot be negative")
    private Integer availableResources;

    @Size(max = 500, message = "Assessment notes cannot exceed 500 characters")
    private String assessmentNotes;
}