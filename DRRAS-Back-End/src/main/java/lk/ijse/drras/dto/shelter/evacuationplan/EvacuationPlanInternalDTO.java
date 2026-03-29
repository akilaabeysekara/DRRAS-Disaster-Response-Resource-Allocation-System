package lk.ijse.drras.dto.shelter.evacuationplan;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EvacuationPlanInternalDTO {

    private String id;

    private String planName;

    private String evacuationStrategy;

    private Integer estimatedPeople;

    private Boolean active;

    private String disasterZoneId;

    private String rescueTeamId;

    private String operationTaskId;

}