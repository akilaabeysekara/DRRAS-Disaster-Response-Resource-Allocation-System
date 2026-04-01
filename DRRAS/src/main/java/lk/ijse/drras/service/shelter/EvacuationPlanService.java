package lk.ijse.drras.service.shelter;

import lk.ijse.drras.dto.shelter.evacuationplan.*;

import java.util.List;

public interface EvacuationPlanService {

    //Create evacuation plan
    EvacuationPlanResponseDTO createEvacuationPlan(EvacuationPlanCreateDTO dto);

    //Update evacuation plan
    EvacuationPlanResponseDTO updateEvacuationPlan(String id, EvacuationPlanUpdateDTO dto);

    //Get evacuation plan by id
    EvacuationPlanResponseDTO getEvacuationPlan(String id);

    //Get all evacuation plans
    List<EvacuationPlanResponseDTO> getAllEvacuationPlans();

    //Delete evacuation plan
    void deleteEvacuationPlan(String id);
}