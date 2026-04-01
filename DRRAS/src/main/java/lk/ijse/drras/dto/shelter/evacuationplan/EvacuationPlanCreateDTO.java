package lk.ijse.drras.dto.shelter.evacuationplan;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EvacuationPlanCreateDTO {

    @NotBlank(message = "Plan name is required")
    @Size(max = 150, message = "Plan name cannot exceed 150 characters")
    private String planName;

    @NotBlank(message = "Evacuation strategy is required")
    @Size(max = 1000, message = "Strategy description cannot exceed 1000 characters")
    private String evacuationStrategy;

    @NotNull(message = "Estimated people count is required")
    @Min(value = 1, message = "Estimated people must be at least 1")
    private Integer estimatedPeople;

    private Boolean active;

    @NotBlank(message = "Disaster zone ID is required")
    private String disasterZoneId;

    @NotBlank(message = "Rescue team ID is required")
    private String rescueTeamId;

    @NotBlank(message = "Operation task ID is required")
    private String operationTaskId;

}