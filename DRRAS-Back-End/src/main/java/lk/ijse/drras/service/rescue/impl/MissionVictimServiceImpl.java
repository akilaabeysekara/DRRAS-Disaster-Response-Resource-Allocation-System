package lk.ijse.drras.service.rescue.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimCreateDTO;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimResponseDTO;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimUpdateDTO;
import lk.ijse.drras.entity.rescue.MissionVictim;
import lk.ijse.drras.mapper.rescue.MissionVictimMapper;
import lk.ijse.drras.repository.rescue.MissionVictimRepository;
import lk.ijse.drras.service.rescue.MissionVictimService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MissionVictimServiceImpl implements MissionVictimService {

    private final MissionVictimRepository repository;
    private final MissionVictimMapper mapper;
    private final IdGenerator idGenerator;

    //Create mission victim
    @Override
    public MissionVictimResponseDTO create(MissionVictimCreateDTO dto) {

        //Convert DTO to entity
        MissionVictim entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("mission_victim", "MVI"));

        //Save to database
        MissionVictim saved = repository.save(entity);

        //Return response
        return mapper.toResponseDTO(saved);
    }


    //Update mission victim
    @Override
    public MissionVictimResponseDTO update(String id, MissionVictimUpdateDTO dto) {

        //Find entity
        MissionVictim entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mission victim not found"));

        //Update fields
        mapper.updateEntity(dto, entity);

        //Save changes
        MissionVictim updated = repository.save(entity);

        return mapper.toResponseDTO(updated);
    }


    //Get mission victim by id
    @Override
    public MissionVictimResponseDTO getById(String id) {

        MissionVictim entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mission victim not found"));

        return mapper.toResponseDTO(entity);
    }


    //Get all mission victims
    @Override
    public List<MissionVictimResponseDTO> getAll() {

        List<MissionVictim> list = repository.findAll();

        return mapper.toResponseDTOList(list);
    }


    //Delete mission victim
    @Override
    public void delete(String id) {

        MissionVictim entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mission victim not found"));

        repository.delete(entity);
    }
}