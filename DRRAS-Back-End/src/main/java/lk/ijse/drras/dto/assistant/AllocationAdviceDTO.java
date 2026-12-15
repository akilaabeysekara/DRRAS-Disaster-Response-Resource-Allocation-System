package lk.ijse.drras.dto.assistant;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class AllocationAdviceDTO {

    private UUID victimRequestId;
    private List<AllocationCandidateDTO> candidates = new ArrayList<>();
    private List<String> limitations = new ArrayList<>();
}
