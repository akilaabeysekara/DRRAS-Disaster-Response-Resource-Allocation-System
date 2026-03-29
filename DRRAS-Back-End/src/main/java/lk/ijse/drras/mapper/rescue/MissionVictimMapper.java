package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimCreateDTO;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimUpdateDTO;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimResponseDTO;
import lk.ijse.drras.entity.rescue.MissionVictim;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.VictimRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MissionVictimMapper {

    // RequestDTO >>>> Entity
    public MissionVictim toEntity(MissionVictimCreateDTO dto) {

        if (dto == null) {
            return null;
        }

        MissionVictim missionVictim = new MissionVictim();

        RescueMission mission = new RescueMission();
        mission.setId(dto.getRescueMissionId());

        VictimRequest victimRequest = new VictimRequest();
        victimRequest.setId(dto.getVictimRequestId());

        missionVictim.setRescueMission(mission);
        missionVictim.setVictimRequest(victimRequest);
        missionVictim.setRescueStatus(dto.getRescueStatus());
        missionVictim.setNotes(dto.getNotes());

        return missionVictim;
    }


    // Entity >>>> ResponseDTO
    public MissionVictimResponseDTO toResponseDTO(MissionVictim entity) {

        if (entity == null) {
            return null;
        }

        return MissionVictimResponseDTO.builder()
                .id(entity.getId())
                .rescueMissionId(
                        entity.getRescueMission() != null ?
                                entity.getRescueMission().getId() : null
                )
                .victimRequestId(
                        entity.getVictimRequest() != null ?
                                entity.getVictimRequest().getId() : null
                )
                .rescueStatus(entity.getRescueStatus())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt() != null ? entity.getCreatedAt().toString() : null)
                .updatedAt(entity.getUpdatedAt() != null ? entity.getUpdatedAt().toString() : null)
                .build();
    }


    // UpdateDTO >>>> Entity
    public void updateEntity(MissionVictimUpdateDTO dto, MissionVictim entity) {

        if (dto == null || entity == null) {
            return;
        }

        if (dto.getRescueStatus() != null) {
            entity.setRescueStatus(dto.getRescueStatus());
        }

        if (dto.getNotes() != null) {
            entity.setNotes(dto.getNotes());
        }
    }


    // Entity List >>>> ResponseDTO List
    public List<MissionVictimResponseDTO> toResponseDTOList(List<MissionVictim> entities) {

        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

}