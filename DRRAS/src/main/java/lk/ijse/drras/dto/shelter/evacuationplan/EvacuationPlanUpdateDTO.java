package lk.ijse.drras.dto.shelter.evacuationplan;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EvacuationPlanUpdateDTO {

    @Size(max = 150, message = "Plan name cannot exceed 150 characters")
    private String planName;

    @Size(max = 1000, message = "Strategy description cannot exceed 1000 characters")
    private String evacuationStrategy;

    @Min(value = 1, message = "Estimated people must be at least 1")
    private Integer estimatedPeople;

    private Boolean active;

    private String disasterZoneId;

    private String rescueTeamId;

    private String operationTaskId;

}