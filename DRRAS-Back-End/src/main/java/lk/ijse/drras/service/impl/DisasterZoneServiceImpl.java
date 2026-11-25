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
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DisasterZoneServiceImpl implements DisasterZoneService {

    private final DisasterZoneRepository disasterZoneRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final ModelMapper modelMapper;

    //Create disaster zone
    @Override
    public DisasterZoneDTO createDisasterZone(DisasterZoneDTO dto) {

        //Validate disaster event exists
        DisasterEvent disasterEvent = disasterEventRepository.findById(UUID.fromString(dto.getDisasterEventId()))
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        //Validate location exists
        GeoLocation location = geoLocationRepository.findById(UUID.fromString(dto.getLocationId()))
                .orElseThrow(() -> new CustomException("Location not found"));

        DisasterZone disasterZone = modelMapper.map(dto, DisasterZone.class);

        disasterZone.setDisasterEvent(disasterEvent);
        disasterZone.setLocation(location);

        DisasterZone savedZone = disasterZoneRepository.save(disasterZone);

        return convertToDTO(savedZone);
    }

    //Update disaster zone
    @Override
    public DisasterZoneDTO updateDisasterZone(UUID id, DisasterZoneDTO dto) {

        DisasterZone disasterZone = disasterZoneRepository.findById(id)
                .orElseThrow(() -> new CustomException("Disaster zone not found"));

        //Update fields safely
        if (dto.getZoneName() != null) {
            disasterZone.setZoneName(dto.getZoneName());
        }

        //Update disaster event if provided
        if (dto.getDisasterEventId() != null && !dto.getDisasterEventId().equals(disasterZone.getDisasterEvent().getId().toString())) {
            DisasterEvent disasterEvent = disasterEventRepository.findById(UUID.fromString(dto.getDisasterEventId()))
                    .orElseThrow(() -> new CustomException("Disaster event not found"));
            disasterZone.setDisasterEvent(disasterEvent);
        }

        //Update location if provided
        if (dto.getLocationId() != null && !dto.getLocationId().equals(disasterZone.getLocation().getId().toString())) {
            GeoLocation location = geoLocationRepository.findById(UUID.fromString(dto.getLocationId()))
                    .orElseThrow(() -> new CustomException("Location not found"));
            disasterZone.setLocation(location);
        }

        DisasterZone updatedZone = disasterZoneRepository.save(disasterZone);

        return convertToDTO(updatedZone);
    }

    //Get disaster zone by ID
    @Override
    public DisasterZoneDTO getDisasterZoneById(UUID id) {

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
    public void deleteDisasterZone(UUID id) {

        DisasterZone disasterZone = disasterZoneRepository.findById(id)
                .orElseThrow(() -> new CustomException("Disaster zone not found"));

        disasterZoneRepository.delete(disasterZone);
    }

    //Convert Entity -> DTO
    private DisasterZoneDTO convertToDTO(DisasterZone disasterZone) {

        DisasterZoneDTO dto = new DisasterZoneDTO();

        dto.setId(disasterZone.getId().toString());
        dto.setZoneName(disasterZone.getZoneName());
        dto.setDisasterEventId(disasterZone.getDisasterEvent().getId().toString());
        dto.setLocationId(disasterZone.getLocation().getId().toString());
        dto.setCreatedAt(disasterZone.getCreatedAt());
        dto.setUpdatedAt(disasterZone.getUpdatedAt());

        return dto;
    }
}