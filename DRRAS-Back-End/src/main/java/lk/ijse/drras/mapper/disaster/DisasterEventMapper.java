package lk.ijse.drras.mapper.disaster;

import lk.ijse.drras.dto.disaster.disasterevent.DisasterEventCreateDTO;
import lk.ijse.drras.dto.disaster.disasterevent.DisasterEventUpdateDTO;
import lk.ijse.drras.dto.disaster.disasterevent.DisasterEventResponseDTO;
import lk.ijse.drras.dto.disaster.disasterevent.DisasterEventInternalDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.location.GeoLocation;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DisasterEventMapper {

    // CreateDTO >>>> Entity
    public DisasterEvent toEntity(DisasterEventCreateDTO dto, GeoLocation location) {

        if (dto == null) return null;

        DisasterEvent disasterEvent = new DisasterEvent();

        disasterEvent.setDisasterType(dto.getDisasterType());
        disasterEvent.setDescription(dto.getDescription());
        disasterEvent.setLocation(location);
        disasterEvent.setStartTime(dto.getStartTime());
        disasterEvent.setEndTime(dto.getEndTime());
        disasterEvent.setIsActive(dto.getIsActive());

        return disasterEvent;
    }


    // UpdateDTO >>>> Entity
    public void updateEntity(DisasterEventUpdateDTO dto, DisasterEvent entity, GeoLocation location) {

        if (dto == null || entity == null) return;

        entity.setDisasterType(dto.getDisasterType());
        entity.setDescription(dto.getDescription());
        entity.setLocation(location);
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setIsActive(dto.getIsActive());
    }


    // Entity >>>> ResponseDTO
    public DisasterEventResponseDTO toResponseDTO(DisasterEvent entity) {

        if (entity == null) return null;

        DisasterEventResponseDTO dto = new DisasterEventResponseDTO();

        dto.setId(entity.getId());
        dto.setDisasterType(entity.getDisasterType());
        dto.setDescription(entity.getDescription());

        if (entity.getLocation() != null) {
            dto.setLocationId(entity.getLocation().getId());
            dto.setLocationName(entity.getLocation().getDistrict());
        }

        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setIsActive(entity.getIsActive());

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }


    // Entity >>>> InternalDTO
    public DisasterEventInternalDTO toInternalDTO(DisasterEvent entity) {

        if (entity == null) return null;

        DisasterEventInternalDTO dto = new DisasterEventInternalDTO();

        dto.setId(entity.getId());
        dto.setDisasterType(entity.getDisasterType());
        dto.setDescription(entity.getDescription());

        if (entity.getLocation() != null) {
            dto.setLocationId(entity.getLocation().getId());
        }

        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setIsActive(entity.getIsActive());

        return dto;
    }


    // List<Entity> >>>> List<ResponseDTO>
    public List<DisasterEventResponseDTO> toResponseDTOList(List<DisasterEvent> entities) {

        if (entities == null) return List.of();

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}