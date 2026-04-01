package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DisasterZoneDTO;
import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.DisasterZone;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.DisasterZoneRepository;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.service.DisasterZoneService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DisasterZoneServiceImpl implements DisasterZoneService {

    private final DisasterZoneRepository disasterZoneRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final ModelMapper modelMapper;
    private final IdGenerator idGenerator;

    //Create disaster zone
    @Override
    public DisasterZoneDTO createDisasterZone(DisasterZoneDTO dto) {

        //Validate disaster event exists
        DisasterEvent disasterEvent = disasterEventRepository.findById(dto.getDisasterEventId())
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        //Validate location exists
        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new CustomException("Location not found"));

        DisasterZone disasterZone = modelMapper.map(dto, DisasterZone.class);

        disasterZone.setId(idGenerator.generate("disaster_zones", "DZN"));
        disasterZone.setDisasterEvent(disasterEvent);
        disasterZone.setLocation(location);

        DisasterZone savedZone = disasterZoneRepository.save(disasterZone);

        return convertToDTO(savedZone);
    }

    //Update disaster zone
    @Override
    public DisasterZoneDTO updateDisasterZone(String id, DisasterZoneDTO dto) {

        DisasterZone disasterZone = disasterZoneRepository.findById(id)
                .orElseThrow(() -> new CustomException("Disaster zone not found"));

        //Update fields safely
        if (dto.getZoneName() != null) {
            disasterZone.setZoneName(dto.getZoneName());
        }

        //Update disaster event if provided
        if (dto.getDisasterEventId() != null && !dto.getDisasterEventId().equals(disasterZone.getDisasterEvent().getId())) {
            DisasterEvent disasterEvent = disasterEventRepository.findById(dto.getDisasterEventId())
                    .orElseThrow(() -> new CustomException("Disaster event not found"));
            disasterZone.setDisasterEvent(disasterEvent);
        }

        //Update location if provided
        if (dto.getLocationId() != null && !dto.getLocationId().equals(disasterZone.getLocation().getId())) {
            GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new CustomException("Location not found"));
            disasterZone.setLocation(location);
        }

        DisasterZone updatedZone = disasterZoneRepository.save(disasterZone);

        return convertToDTO(updatedZone);
    }

    //Get disaster zone by ID
    @Override
    public DisasterZoneDTO getDisasterZoneById(String id) {

        DisasterZone disasterZone = disasterZoneRepository.findById(id)
                .orElseThrow(() -> new CustomException("Disaster zone not found"));

        return convertToDTO(disasterZone);
    }

    //Get all disaster zones
    @Override
    public List<DisasterZoneDTO> getAllDisasterZones() {

        return disasterZoneRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Get active disaster zones
    @Override
    public List<DisasterZoneDTO> getActiveDisasterZones() {
        return disasterZoneRepository.findAll()
                .stream()
                .filter(zone -> zone.getDisasterEvent().getActive())
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete disaster zone
    @Override
    public void deleteDisasterZone(String id) {

        DisasterZone disasterZone = disasterZoneRepository.findById(id)
                .orElseThrow(() -> new CustomException("Disaster zone not found"));

        disasterZoneRepository.delete(disasterZone);
    }

    //Convert Entity -> DTO
    private DisasterZoneDTO convertToDTO(DisasterZone disasterZone) {

        DisasterZoneDTO dto = new DisasterZoneDTO();

        dto.setId(disasterZone.getId());
        dto.setZoneName(disasterZone.getZoneName());
        dto.setDisasterEventId(disasterZone.getDisasterEvent().getId());
        dto.setLocationId(disasterZone.getLocation().getId());
        dto.setCreatedAt(disasterZone.getCreatedAt());
        dto.setUpdatedAt(disasterZone.getUpdatedAt());

        return dto;
    }
}