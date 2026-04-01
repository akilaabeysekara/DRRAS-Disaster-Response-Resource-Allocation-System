package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DisasterEventDTO;
import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.service.DisasterEventService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DisasterEventServiceImpl implements DisasterEventService {

    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final ModelMapper modelMapper;
    private final IdGenerator idGenerator;

    //Create disaster event
    @Override
    public DisasterEventDTO createDisasterEvent(DisasterEventDTO dto) {

        //Validate location exists
        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new CustomException("Location not found"));

        DisasterEvent disasterEvent = modelMapper.map(dto, DisasterEvent.class);

        disasterEvent.setId(idGenerator.generate("disaster_events", "DEV"));
        disasterEvent.setLocation(location);

        DisasterEvent savedEvent = disasterEventRepository.save(disasterEvent);

        return convertToDTO(savedEvent);
    }

    //Update disaster event
    @Override
    public DisasterEventDTO updateDisasterEvent(String id, DisasterEventDTO dto) {

        DisasterEvent disasterEvent = disasterEventRepository.findById(id)
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        //Update fields safely
        if (dto.getDisasterType() != null) {
            disasterEvent.setDisasterType(dto.getDisasterType());
        }

        if (dto.getDescription() != null) {
            disasterEvent.setDescription(dto.getDescription());
        }

        if (dto.getStartTime() != null) {
            disasterEvent.setStartTime(dto.getStartTime());
        }

        if (dto.getActive() != null) {
            disasterEvent.setActive(dto.getActive());
        }

        //Update location if provided
        if (dto.getLocationId() != null && !dto.getLocationId().equals(disasterEvent.getLocation().getId())) {
            GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new CustomException("Location not found"));
            disasterEvent.setLocation(location);
        }

        DisasterEvent updatedEvent = disasterEventRepository.save(disasterEvent);

        return convertToDTO(updatedEvent);
    }

    //Get disaster event by ID
    @Override
    public DisasterEventDTO getDisasterEventById(String id) {

        DisasterEvent disasterEvent = disasterEventRepository.findById(id)
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        return convertToDTO(disasterEvent);
    }

    //Get all disaster events
    @Override
    public List<DisasterEventDTO> getAllDisasterEvents() {

        return disasterEventRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Get active disaster events
    @Override
    public List<DisasterEventDTO> getActiveDisasterEvents() {

        return disasterEventRepository.findAll()
                .stream()
                .filter(event -> event.getActive())
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete disaster event
    @Override
    public void deleteDisasterEvent(String id) {

        DisasterEvent disasterEvent = disasterEventRepository.findById(id)
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        disasterEventRepository.delete(disasterEvent);
    }

    //Convert Entity -> DTO
    private DisasterEventDTO convertToDTO(DisasterEvent disasterEvent) {

        DisasterEventDTO dto = new DisasterEventDTO();

        dto.setId(disasterEvent.getId());
        dto.setDisasterType(disasterEvent.getDisasterType());
        dto.setDescription(disasterEvent.getDescription());
        dto.setStartTime(disasterEvent.getStartTime());
        dto.setActive(disasterEvent.getActive());
        dto.setLocationId(disasterEvent.getLocation().getId());
        dto.setCreatedAt(disasterEvent.getCreatedAt());
        dto.setUpdatedAt(disasterEvent.getUpdatedAt());

        return dto;
    }
}