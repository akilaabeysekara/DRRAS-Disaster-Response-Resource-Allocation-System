package lk.ijse.drras.service.shelter.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.shelter.evacuationplan.*;
import lk.ijse.drras.entity.shelter.EvacuationPlan;
import lk.ijse.drras.mapper.shelter.EvacuationPlanMapper;
import lk.ijse.drras.repository.shelter.EvacuationPlanRepository;
import lk.ijse.drras.service.shelter.EvacuationPlanService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EvacuationPlanServiceImpl implements EvacuationPlanService {

    private final EvacuationPlanRepository evacuationPlanRepository;
    private final EvacuationPlanMapper mapper;
    private final IdGenerator idGenerator;

    //Create evacuation plan
    @Override
    public EvacuationPlanResponseDTO createEvacuationPlan(EvacuationPlanCreateDTO dto) {

        //Convert DTO to entity
        EvacuationPlan entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("evacuation_plan", "EVP"));

        //Save entity
        evacuationPlanRepository.save(entity);

        //Return response
        return mapper.toResponseDTO(entity);
    }

    //Update evacuation plan
    @Override
    public EvacuationPlanResponseDTO updateEvacuationPlan(String id, EvacuationPlanUpdateDTO dto) {

        //Find existing plan
        EvacuationPlan entity = evacuationPlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evacuation plan not found"));

        //Update entity fields
        mapper.updateEntity(dto, entity);

        //Save updated entity
        evacuationPlanRepository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Get evacuation plan by ID
    @Override
    public EvacuationPlanResponseDTO getEvacuationPlan(String id) {

        EvacuationPlan entity = evacuationPlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evacuation plan not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all evacuation plans
    @Override
    public List<EvacuationPlanResponseDTO> getAllEvacuationPlans() {

        List<EvacuationPlan> plans = evacuationPlanRepository.findAll();

        return mapper.toResponseDTOList(plans);
    }

    //Delete evacuation plan
    @Override
    public void deleteEvacuationPlan(String id) {

        EvacuationPlan entity = evacuationPlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evacuation plan not found"));

        evacuationPlanRepository.delete(entity);
    }
}