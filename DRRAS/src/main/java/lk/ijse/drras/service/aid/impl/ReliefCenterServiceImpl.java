package lk.ijse.drras.service.aid.impl;

import lk.ijse.drras.dto.aid.reliefcenter.*;
import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.mapper.aid.ReliefCenterMapper;
import lk.ijse.drras.repository.aid.ReliefCenterRepository;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.service.aid.ReliefCenterService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReliefCenterServiceImpl implements ReliefCenterService {

    private final ReliefCenterRepository reliefCenterRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final ReliefCenterMapper reliefCenterMapper;
    private final IdGenerator idGenerator;

    //Create relief center
    @Override
    public ReliefCenterResponseDTO create(ReliefCenterCreateDTO dto) {

        //Find location
        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));

        //Map dto to entity
        ReliefCenter entity = reliefCenterMapper.toEntity(dto, location);

        //Generate id
        entity.setId(idGenerator.generate("relief_center","RFC"));

        //Save entity
        ReliefCenter saved = reliefCenterRepository.save(entity);

        //Return response dto
        return reliefCenterMapper.toResponseDTO(saved);
    }

    //Update relief center
    @Override
    public ReliefCenterResponseDTO update(String id, ReliefCenterUpdateDTO dto) {

        //Find existing center
        ReliefCenter entity = reliefCenterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Relief center not found"));

        //Find location
        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));

        //Update entity fields
        reliefCenterMapper.updateEntity(dto, entity, location);

        //Save updated entity
        ReliefCenter updated = reliefCenterRepository.save(entity);

        return reliefCenterMapper.toResponseDTO(updated);
    }

    //Get center by id
    @Override
    public ReliefCenterResponseDTO getById(String id) {

        ReliefCenter entity = reliefCenterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Relief center not found"));

        return reliefCenterMapper.toResponseDTO(entity);
    }

    //Get all centers
    @Override
    public List<ReliefCenterResponseDTO> getAll() {

        List<ReliefCenter> list = reliefCenterRepository.findAll();

        return reliefCenterMapper.toResponseDTOList(list);
    }

    //Delete center
    @Override
    public void delete(String id) {

        ReliefCenter entity = reliefCenterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Relief center not found"));

        reliefCenterRepository.delete(entity);
    }
}