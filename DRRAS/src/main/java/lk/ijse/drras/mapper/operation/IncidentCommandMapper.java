package lk.ijse.drras.mapper.operation;

import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandInternalDTO;
import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandCreateDTO;
import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandUpdateDTO;
import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandResponseDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.operation.IncidentCommand;
import lk.ijse.drras.entity.rescue.RescueTeam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IncidentCommandMapper {

    // RequestDTO >>>> Entity

    public IncidentCommand toEntity(IncidentCommandCreateDTO dto) {

        IncidentCommand command = new IncidentCommand();

        command.setCommandName(dto.getCommandName());
        command.setCommandCenterLocation(dto.getCommandCenterLocation());
        command.setActive(dto.getActive());

        if (dto.getDisasterEventId() != null) {
            DisasterEvent disaster = new DisasterEvent();
            disaster.setId(dto.getDisasterEventId());
            command.setDisasterEvent(disaster);
        }

        if (dto.getLeadTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getLeadTeamId());
            command.setLeadTeam(team);
        }

        return command;
    }


    // Entity >>>> ResponseDTO

    public IncidentCommandResponseDTO toResponse(IncidentCommand command) {

        IncidentCommandResponseDTO dto = new IncidentCommandResponseDTO();

        dto.setId(command.getId());
        dto.setCommandName(command.getCommandName());
        dto.setCommandCenterLocation(command.getCommandCenterLocation());
        dto.setActive(command.getActive());

        if (command.getDisasterEvent() != null) {
            dto.setDisasterEventId(command.getDisasterEvent().getId());
        }

        if (command.getLeadTeam() != null) {
            dto.setLeadTeamId(command.getLeadTeam().getId());
        }

        if (command.getTasks() != null) {
            dto.setTaskCount(command.getTasks().size());
        } else {
            dto.setTaskCount(0);
        }

        if (command.getCommunications() != null) {
            dto.setCommunicationCount(command.getCommunications().size());
        } else {
            dto.setCommunicationCount(0);
        }

        dto.setCreatedAt(command.getCreatedAt());
        dto.setUpdatedAt(command.getUpdatedAt());

        return dto;
    }


    // Entity >>>> Internal DTO

    public IncidentCommandInternalDTO toDTO(IncidentCommand command) {

        IncidentCommandInternalDTO dto = new IncidentCommandInternalDTO();

        dto.setId(command.getId());
        dto.setCommandName(command.getCommandName());
        dto.setCommandCenterLocation(command.getCommandCenterLocation());
        dto.setActive(command.getActive());

        if (command.getDisasterEvent() != null) {
            dto.setDisasterEventId(command.getDisasterEvent().getId());
        }

        if (command.getLeadTeam() != null) {
            dto.setLeadTeamId(command.getLeadTeam().getId());
        }

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(IncidentCommand command, IncidentCommandUpdateDTO dto) {

        if (dto.getCommandName() != null) {
            command.setCommandName(dto.getCommandName());
        }

        if (dto.getCommandCenterLocation() != null) {
            command.setCommandCenterLocation(dto.getCommandCenterLocation());
        }

        if (dto.getActive() != null) {
            command.setActive(dto.getActive());
        }

        if (dto.getDisasterEventId() != null) {
            DisasterEvent disaster = new DisasterEvent();
            disaster.setId(dto.getDisasterEventId());
            command.setDisasterEvent(disaster);
        }

        if (dto.getLeadTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getLeadTeamId());
            command.setLeadTeam(team);
        }
    }


    // Entity List >>>> ResponseDTO List

    public List<IncidentCommandResponseDTO> toResponseList(List<IncidentCommand> commands) {
        return commands.stream()
                .map(this::toResponse)
                .toList();
    }
}