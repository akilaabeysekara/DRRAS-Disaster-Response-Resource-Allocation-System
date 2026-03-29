package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.rescueupdate.RescueUpdateCreateDTO;
import lk.ijse.drras.dto.rescue.rescueupdate.RescueUpdateResponseDTO;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueUpdate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RescueUpdateMapper {

    // RequestDTO >>>> Entity

    public RescueUpdate toEntity(
            RescueUpdateCreateDTO dto,
            GeoLocation location,
            RescueMission rescueMission,
            String id
    ) {

        if (dto == null) return null;

        RescueUpdate rescueUpdate = new RescueUpdate();

        rescueUpdate.setId(id);
        rescueUpdate.setUpdateMessage(dto.getUpdateMessage());
        rescueUpdate.setUpdateType(dto.getUpdateType());
        rescueUpdate.setLocation(location);
        rescueUpdate.setRescueMission(rescueMission);

        return rescueUpdate;
    }

    // Entity >>>> ResponseDTO

    public RescueUpdateResponseDTO toResponseDTO(RescueUpdate entity) {

        if (entity == null) return null;

        return RescueUpdateResponseDTO.builder()
                .id(entity.getId())
                .updateMessage(entity.getUpdateMessage())
                .updateType(entity.getUpdateType())
                .locationId(
                        entity.getLocation() != null
                                ? entity.getLocation().getId()
                                : null
                )
                .rescueMissionId(
                        entity.getRescueMission() != null
                                ? entity.getRescueMission().getId()
                                : null
                )
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    // Entity List >>>> ResponseDTO List

    public List<RescueUpdateResponseDTO> toResponseDTOList(List<RescueUpdate> entities) {

        if (entities == null) return null;

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}