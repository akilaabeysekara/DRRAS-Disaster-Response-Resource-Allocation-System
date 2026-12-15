package lk.ijse.drras.dto.assistant;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class AllocationCandidateDTO {

    private String kind;
    private UUID targetId;
    private String label;
    private Double distanceKm;
    private Integer freeQuantity;
    private Integer freeBeds;
    private Integer suggestedQuantity;
    private List<DecisionFactorDTO> reasons = new ArrayList<>();
    private List<String> evidenceIds = new ArrayList<>();
    private List<String> limitations = new ArrayList<>();
}
