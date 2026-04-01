package lk.ijse.drras.service.rescue.impl;

import lk.ijse.drras.dto.rescue.victimrequest.*;
import lk.ijse.drras.entity.rescue.VictimRequest;
import lk.ijse.drras.enums.disaster.PriorityLevel;
import lk.ijse.drras.enums.rescue.RequestStatus;
import lk.ijse.drras.mapper.rescue.VictimRequestMapper;
import lk.ijse.drras.repository.rescue.VictimRequestRepository;
import lk.ijse.drras.service.rescue.VictimRequestService;
import lk.ijse.drras.service.scoring.SeverityScoringService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VictimRequestServiceImpl implements VictimRequestService {

    private final VictimRequestRepository repository;
    private final VictimRequestMapper mapper;
    private final IdGenerator idGenerator;
    private final SeverityScoringService severityScoringService;


    @Override
    public VictimRequestResponseDTO create(VictimRequestCreateDTO dto) {

        //Convert DTO to entity
        VictimRequest entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("victim_request", "VRQ"));

        //Default status
        entity.setStatus(RequestStatus.PENDING);

        //Calculate severity score
        double score = severityScoringService.calculateSeverity(
                dto.getEmergencyType(),
                dto.getVictimCondition(),
                dto.getNumberOfPeople()
        );

        entity.setSeverityScore(score);

        //Calculate priority
        PriorityLevel priority =
                severityScoringService.calculatePriority(score);

        entity.setPriorityLevel(priority);

        //Save entity
        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }


    @Override
    public VictimRequestResponseDTO update(String id, VictimRequestUpdateDTO dto) {

        //Find request
        VictimRequest entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("VictimRequest not found"));

        //Update fields
        mapper.updateEntity(dto, entity);

        //Recalculate severity if required
        double score = severityScoringService.calculateSeverity(
                entity.getEmergencyType(),
                entity.getVictimCondition(),
                entity.getNumberOfPeople()
        );

        entity.setSeverityScore(score);
        entity.setPriorityLevel(
                severityScoringService.calculatePriority(score)
        );

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }


    @Override
    public VictimRequestResponseDTO getById(String id) {

        //Find request
        VictimRequest entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("VictimRequest not found"));

        return mapper.toResponseDTO(entity);
    }


    @Override
    public List<VictimRequestResponseDTO> getAll() {

        //Fetch all requests
        List<VictimRequest> list = repository.findAll();

        return mapper.toResponseDTOList(list);
    }


    @Override
    public void delete(String id) {

        //Check existence
        if (!repository.existsById(id)) {
            throw new RuntimeException("VictimRequest not found");
        }

        repository.deleteById(id);
    }
}