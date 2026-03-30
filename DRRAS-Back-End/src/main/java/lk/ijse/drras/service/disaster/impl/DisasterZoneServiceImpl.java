package lk.ijse.drras.service.disaster.impl;

import lk.ijse.drras.dto.disaster.disasterzone.*;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.mapper.disaster.DisasterZoneMapper;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.service.disaster.DisasterZoneService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DisasterZoneServiceImpl implements DisasterZoneService {

    private final DisasterZoneRepository repository;
    private final DisasterZoneMapper mapper;
    private final IdGenerator idGenerator;

    //Create new disaster zone
    @Override
    public DisasterZoneResponseDTO create(DisasterZoneCreateDTO dto) {

        DisasterZone zone = mapper.toEntity(dto);

        //Generate ID
        zone.setId(idGenerator.generate("disaster_zone","DZN"));

        DisasterZone saved = repository.save(zone);

        return mapper.toResponseDTO(saved);
    }

    //Update disaster zone
    @Override
    public DisasterZoneResponseDTO update(String id, DisasterZoneUpdateDTO dto) {

        DisasterZone zone = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("DisasterZone not found"));

        mapper.updateEntity(dto, zone);

        DisasterZone updated = repository.save(zone);

        return mapper.toResponseDTO(updated);
    }

    //Get zone by ID
    @Override
    public DisasterZoneResponseDTO getById(String id) {

        DisasterZone zone = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("DisasterZone not found"));

        return mapper.toResponseDTO(zone);
    }

    //Get all zones
    @Override
    public List<DisasterZoneResponseDTO> getAll() {

        List<DisasterZone> zones = repository.findAll();

        return mapper.toResponseDTOList(zones);
    }

    //Delete zone
    @Override
    public void delete(String id) {

        if(!repository.existsById(id)){
            throw new RuntimeException("DisasterZone not found");
        }

        repository.deleteById(id);
    }
}