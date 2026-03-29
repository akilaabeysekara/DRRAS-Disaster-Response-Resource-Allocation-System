package lk.ijse.drras.mapper.operation;

import lk.ijse.drras.dto.operation.communicationlog.CommunicationLogInternalDTO;
import lk.ijse.drras.dto.operation.communicationlog.CommunicationLogCreateDTO;
import lk.ijse.drras.dto.operation.communicationlog.CommunicationLogUpdateDTO;
import lk.ijse.drras.dto.operation.communicationlog.CommunicationLogResponseDTO;
import lk.ijse.drras.entity.operation.CommunicationLog;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CommunicationLogMapper {

    // CreateDTO >>>> Entity
    public CommunicationLog toEntity(CommunicationLogCreateDTO dto) {

        CommunicationLog entity = new CommunicationLog();

        entity.setMessage(dto.getMessage());
        entity.setChannel(dto.getChannel());
        entity.setPriority(dto.getPriority());

        return entity;
    }


    // UpdateDTO >>>> Entity
    public void updateEntity(CommunicationLogUpdateDTO dto, CommunicationLog entity) {

        if (dto.getMessage() != null) {
            entity.setMessage(dto.getMessage());
        }

        if (dto.getChannel() != null) {
            entity.setChannel(dto.getChannel());
        }

        if (dto.getPriority() != null) {
            entity.setPriority(dto.getPriority());
        }
    }


    // Entity >>>> ResponseDTO
    public CommunicationLogResponseDTO toResponseDTO(CommunicationLog entity) {

        CommunicationLogResponseDTO dto = new CommunicationLogResponseDTO();

        dto.setId(entity.getId());
        dto.setMessage(entity.getMessage());
        dto.setChannel(entity.getChannel());
        dto.setPriority(entity.getPriority());

        if (entity.getSenderTeam() != null) {
            dto.setSenderTeamId(entity.getSenderTeam().getId());
        }

        if (entity.getIncidentCommand() != null) {
            dto.setIncidentCommandId(entity.getIncidentCommand().getId());
        }

        if (entity.getOperationTask() != null) {
            dto.setOperationTaskId(entity.getOperationTask().getId());
        }

        if (entity.getRescueMission() != null) {
            dto.setRescueMissionId(entity.getRescueMission().getId());
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }


    // Entity >>>> InternalDTO
    public CommunicationLogInternalDTO toInternalDTO(CommunicationLog entity) {

        CommunicationLogInternalDTO dto = new CommunicationLogInternalDTO();

        dto.setId(entity.getId());
        dto.setMessage(entity.getMessage());
        dto.setChannel(entity.getChannel());
        dto.setPriority(entity.getPriority());

        if (entity.getSenderTeam() != null) {
            dto.setSenderTeamId(entity.getSenderTeam().getId());
        }

        if (entity.getIncidentCommand() != null) {
            dto.setIncidentCommandId(entity.getIncidentCommand().getId());
        }

        if (entity.getOperationTask() != null) {
            dto.setOperationTaskId(entity.getOperationTask().getId());
        }

        if (entity.getRescueMission() != null) {
            dto.setRescueMissionId(entity.getRescueMission().getId());
        }

        return dto;
    }


    // Entity List >>>> ResponseDTO List
    public List<CommunicationLogResponseDTO> toResponseDTOList(List<CommunicationLog> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

}