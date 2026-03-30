package lk.ijse.drras.service.rescue.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.rescuemission.*;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.mapper.rescue.RescueMissionMapper;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.service.rescue.RescueMissionService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RescueMissionServiceImpl implements RescueMissionService {

    private final RescueMissionRepository repository;
    private final RescueMissionMapper mapper;
    private final IdGenerator idGenerator;

    //Create new rescue mission
    @Override
    public RescueMissionResponseDTO createMission(RescueMissionCreateDTO dto) {

        //Map DTO to entity
        RescueMission mission = mapper.toEntity(dto);

        //Generate mission ID
        mission.setId(idGenerator.generate("rescue_mission", "RMS"));

        //Save mission
        repository.save(mission);

        return mapper.toResponse(mission);
    }

    //Get mission by ID
    @Override
    public RescueMissionResponseDTO getMission(String id) {

        RescueMission mission = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));

        return mapper.toResponse(mission);
    }

    //Get all missions
    @Override
    public List<RescueMissionResponseDTO> getAllMissions() {

        List<RescueMission> missions = repository.findAll();

        return mapper.toResponseList(missions);
    }

    //Update mission
    @Override
    public RescueMissionResponseDTO updateMission(String id, RescueMissionUpdateDTO dto) {

        RescueMission mission = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));

        //Update entity using mapper
        mapper.updateEntity(mission, dto);

        repository.save(mission);

        return mapper.toResponse(mission);
    }

    //Delete mission
    @Override
    public void deleteMission(String id) {

        RescueMission mission = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));

        repository.delete(mission);
    }
}