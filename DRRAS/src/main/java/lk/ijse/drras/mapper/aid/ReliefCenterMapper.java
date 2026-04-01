package lk.ijse.drras.mapper.aid;

import lk.ijse.drras.dto.aid.reliefcenter.ReliefCenterCreateDTO;
import lk.ijse.drras.dto.aid.reliefcenter.ReliefCenterUpdateDTO;
import lk.ijse.drras.dto.aid.reliefcenter.ReliefCenterInternalDTO;
import lk.ijse.drras.dto.aid.reliefcenter.ReliefCenterResponseDTO;
import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.location.GeoLocation;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ReliefCenterMapper {

    // CreateDTO >>>> Entity
    public ReliefCenter toEntity(ReliefCenterCreateDTO dto, GeoLocation location) {

        ReliefCenter reliefCenter = new ReliefCenter();

        reliefCenter.setCenterName(dto.getCenterName());
        reliefCenter.setCapacity(dto.getCapacity());
        reliefCenter.setContactNumber(dto.getContactNumber());
        reliefCenter.setLocation(location);

        return reliefCenter;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(ReliefCenterUpdateDTO dto, ReliefCenter entity, GeoLocation location) {

        entity.setCenterName(dto.getCenterName());
        entity.setCapacity(dto.getCapacity());
        entity.setContactNumber(dto.getContactNumber());
        entity.setLocation(location);
    }

    // Entity >>>> ResponseDTO
    public ReliefCenterResponseDTO toResponseDTO(ReliefCenter entity) {

        ReliefCenterResponseDTO dto = new ReliefCenterResponseDTO();

        dto.setId(entity.getId());
        dto.setCenterName(entity.getCenterName());
        dto.setCapacity(entity.getCapacity());
        dto.setContactNumber(entity.getContactNumber());

        if (entity.getLocation() != null) {
            dto.setLocationId(entity.getLocation().getId());
        }

        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(entity.getCreatedAt().toString());
        }

        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(entity.getUpdatedAt().toString());
        }

        return dto;
    }

    // Entity >>>> InternalDTO
    public ReliefCenterInternalDTO toInternalDTO(ReliefCenter entity) {

        ReliefCenterInternalDTO dto = new ReliefCenterInternalDTO();

        dto.setId(entity.getId());
        dto.setCenterName(entity.getCenterName());
        dto.setCapacity(entity.getCapacity());
        dto.setContactNumber(entity.getContactNumber());

        if (entity.getLocation() != null) {
            dto.setLocationId(entity.getLocation().getId());
        }

        return dto;
    }

    // Entity List >>>> ResponseDTO List
    public List<ReliefCenterResponseDTO> toResponseDTOList(List<ReliefCenter> entities) {

        return entities
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}