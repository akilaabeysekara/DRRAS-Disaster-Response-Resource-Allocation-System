package lk.ijse.drras.service.rescue.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.victimrescuerecord.*;
import lk.ijse.drras.entity.rescue.VictimRescueRecord;
import lk.ijse.drras.mapper.rescue.VictimRescueRecordMapper;
import lk.ijse.drras.repository.rescue.VictimRescueRecordRepository;
import lk.ijse.drras.service.rescue.VictimRescueRecordService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VictimRescueRecordServiceImpl implements VictimRescueRecordService {

    private final VictimRescueRecordRepository repository;
    private final VictimRescueRecordMapper mapper;
    private final IdGenerator idGenerator;

    //Create rescue record
    @Override
    public VictimRescueRecordResponseDTO create(VictimRescueRecordCreateDTO dto) {

        //Map DTO to entity
        VictimRescueRecord entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("victim_rescue_record", "VRR"));

        //Save to database
        VictimRescueRecord saved = repository.save(entity);

        return mapper.toResponseDTO(saved);
    }

    //Update rescue record
    @Override
    public VictimRescueRecordResponseDTO update(VictimRescueRecordUpdateDTO dto) {

        //Find existing record
        VictimRescueRecord entity = repository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Rescue record not found"));

        //Update fields
        mapper.updateEntity(entity, dto);

        //Save changes
        VictimRescueRecord updated = repository.save(entity);

        return mapper.toResponseDTO(updated);
    }

    //Get record by ID
    @Override
    public VictimRescueRecordResponseDTO getById(String id) {

        VictimRescueRecord entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rescue record not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all records
    @Override
    public List<VictimRescueRecordResponseDTO> getAll() {

        List<VictimRescueRecord> records = repository.findAll();

        return mapper.toResponseDTOList(records);
    }

    //Delete record
    @Override
    public void delete(String id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException("Rescue record not found");
        }

        repository.deleteById(id);
    }
}