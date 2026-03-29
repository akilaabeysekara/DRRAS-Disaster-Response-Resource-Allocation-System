package lk.ijse.drras.mapper.operation;

import lk.ijse.drras.dto.operation.operationtask.OperationTaskCreateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskUpdateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskInternalDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskResponseDTO;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.operation.IncidentCommand;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.RescueTeam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OperationTaskMapper {

    // RequestDTO >>>> Entity

    public OperationTask toEntity(OperationTaskCreateDTO dto) {

        OperationTask task = new OperationTask();

        task.setTaskName(dto.getTaskName());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());

        if (dto.getIncidentCommandId() != null) {
            IncidentCommand incidentCommand = new IncidentCommand();
            incidentCommand.setId(dto.getIncidentCommandId());
            task.setIncidentCommand(incidentCommand);
        }

        if (dto.getAssignedTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getAssignedTeamId());
            task.setAssignedTeam(team);
        }

        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = new DisasterZone();
            zone.setId(dto.getDisasterZoneId());
            task.setDisasterZone(zone);
        }

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            task.setLocation(location);
        }

        return task;
    }


    // Entity >>>> ResponseDTO

    public OperationTaskResponseDTO toResponse(OperationTask task) {

        OperationTaskResponseDTO dto = new OperationTaskResponseDTO();

        dto.setId(task.getId());
        dto.setTaskName(task.getTaskName());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());

        if (task.getIncidentCommand() != null) {
            dto.setIncidentCommandId(task.getIncidentCommand().getId());
        }

        if (task.getAssignedTeam() != null) {
            dto.setAssignedTeamId(task.getAssignedTeam().getId());
        }

        if (task.getDisasterZone() != null) {
            dto.setDisasterZoneId(task.getDisasterZone().getId());
        }

        if (task.getLocation() != null) {
            dto.setLocationId(task.getLocation().getId());
        }

        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());

        return dto;
    }


    // Entity >>>> Internal DTO

    public OperationTaskInternalDTO toDTO(OperationTask task) {

        OperationTaskInternalDTO dto = new OperationTaskInternalDTO();

        dto.setId(task.getId());
        dto.setTaskName(task.getTaskName());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());

        if (task.getIncidentCommand() != null) {
            dto.setIncidentCommandId(task.getIncidentCommand().getId());
        }

        if (task.getAssignedTeam() != null) {
            dto.setAssignedTeamId(task.getAssignedTeam().getId());
        }

        if (task.getDisasterZone() != null) {
            dto.setDisasterZoneId(task.getDisasterZone().getId());
        }

        if (task.getLocation() != null) {
            dto.setLocationId(task.getLocation().getId());
        }

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(OperationTask task, OperationTaskUpdateDTO dto) {

        if (dto.getTaskName() != null) {
            task.setTaskName(dto.getTaskName());
        }

        if (dto.getDescription() != null) {
            task.setDescription(dto.getDescription());
        }

        if (dto.getStatus() != null) {
            task.setStatus(dto.getStatus());
        }

        if (dto.getAssignedTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getAssignedTeamId());
            task.setAssignedTeam(team);
        }

        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = new DisasterZone();
            zone.setId(dto.getDisasterZoneId());
            task.setDisasterZone(zone);
        }

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            task.setLocation(location);
        }
    }


    // Entity List >>>> ResponseDTO List

    public List<OperationTaskResponseDTO> toResponseList(List<OperationTask> tasks) {
        return tasks.stream()
                .map(this::toResponse)
                .toList();
    }
}