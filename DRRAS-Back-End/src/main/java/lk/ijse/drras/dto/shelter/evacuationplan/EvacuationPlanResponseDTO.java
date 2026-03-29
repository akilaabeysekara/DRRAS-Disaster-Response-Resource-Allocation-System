package lk.ijse.drras.dto.shelter.evacuationplan;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class EvacuationPlanResponseDTO {

    private String id;

    private String planName;

    private String evacuationStrategy;

    private Integer estimatedPeople;

    private Boolean active;

    private String disasterZoneId;

    private String rescueTeamId;

    private String operationTaskId;

    private List<String> shelterIds;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}