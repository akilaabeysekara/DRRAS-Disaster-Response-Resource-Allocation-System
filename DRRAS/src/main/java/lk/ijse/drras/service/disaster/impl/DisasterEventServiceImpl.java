package lk.ijse.drras.service.disaster.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.disasterevent.*;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.mapper.disaster.DisasterEventMapper;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.service.disaster.DisasterEventService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DisasterEventServiceImpl implements DisasterEventService {

    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final DisasterEventMapper mapper;
    private final IdGenerator idGenerator;

    //Create disaster event
    @Override
    public DisasterEventResponseDTO create(DisasterEventCreateDTO dto) {

        //Find location
        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));

        //Map DTO -> Entity
        DisasterEvent disasterEvent = mapper.toEntity(dto, location);

        //Generate ID
        disasterEvent.setId(idGenerator.generate("disaster_event", "DSE"));

        //Save
        disasterEventRepository.save(disasterEvent);

        //Return response
        return mapper.toResponseDTO(disasterEvent);
    }


    //Update disaster event
    @Override
    public DisasterEventResponseDTO update(DisasterEventUpdateDTO dto) {

        DisasterEvent entity = disasterEventRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Disaster not found"));

        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));

        //Update entity fields
        mapper.updateEntity(dto, entity, location);

        disasterEventRepository.save(entity);

        return mapper.toResponseDTO(entity);
    }


    //Get disaster by id
    @Override
    public DisasterEventResponseDTO getById(String id) {

        DisasterEvent disaster = disasterEventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Disaster not found"));

        return mapper.toResponseDTO(disaster);
    }


    //Get all disasters
    @Override
    public List<DisasterEventResponseDTO> getAll() {

        List<DisasterEvent> disasters = disasterEventRepository.findAll();

        return mapper.toResponseDTOList(disasters);
    }


    //Delete disaster
    @Override
    public void delete(String id) {

        if (!disasterEventRepository.existsById(id)) {
            throw new RuntimeException("Disaster not found");
        }

        disasterEventRepository.deleteById(id);
    }
}