package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.rescuemission.RescueMissionCreateDTO;
import lk.ijse.drras.dto.rescue.rescuemission.RescueMissionUpdateDTO;
import lk.ijse.drras.dto.rescue.rescuemission.RescueMissionInternalDTO;
import lk.ijse.drras.dto.rescue.rescuemission.RescueMissionResponseDTO;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RescueMissionMapper {

    // RequestDTO >>>> Entity

    public RescueMission toEntity(RescueMissionCreateDTO dto) {

        RescueMission mission = new RescueMission();

        mission.setStatus(dto.getStatus());
        mission.setNotes(dto.getNotes());
        mission.setStartedAt(dto.getStartedAt());
        mission.setCompletedAt(dto.getCompletedAt());

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            mission.setRescueTeam(team);
        }

        if (dto.getVehicleId() != null) {
            RescueVehicle vehicle = new RescueVehicle();
            vehicle.setId(dto.getVehicleId());
            mission.setVehicle(vehicle);
        }

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            mission.setLocation(location);
        }

        if (dto.getOperationTaskId() != null) {
            OperationTask task = new OperationTask();
            task.setId(dto.getOperationTaskId());
            mission.setOperationTask(task);
        }

        return mission;
    }


    // Entity >>>> ResponseDTO

    public RescueMissionResponseDTO toResponse(RescueMission mission) {

        RescueMissionResponseDTO dto = new RescueMissionResponseDTO();

        dto.setId(mission.getId());
        dto.setStatus(mission.getStatus());
        dto.setNotes(mission.getNotes());
        dto.setStartedAt(mission.getStartedAt());
        dto.setCompletedAt(mission.getCompletedAt());

        if (mission.getRescueTeam() != null) {
            dto.setRescueTeamId(mission.getRescueTeam().getId());
        }

        if (mission.getVehicle() != null) {
            dto.setVehicleId(mission.getVehicle().getId());
        }

        if (mission.getLocation() != null) {
            dto.setLocationId(mission.getLocation().getId());
        }

        if (mission.getOperationTask() != null) {
            dto.setOperationTaskId(mission.getOperationTask().getId());
        }

        if (mission.getMissionVictims() != null) {
            dto.setVictimCount(mission.getMissionVictims().size());
        } else {
            dto.setVictimCount(0);
        }

        if (mission.getUpdates() != null) {
            dto.setUpdateCount(mission.getUpdates().size());
        } else {
            dto.setUpdateCount(0);
        }

        dto.setCreatedAt(mission.getCreatedAt());
        dto.setUpdatedAt(mission.getUpdatedAt());

        return dto;
    }


    // Entity >>>> Internal DTO

    public RescueMissionInternalDTO toDTO(RescueMission mission) {

        RescueMissionInternalDTO dto = new RescueMissionInternalDTO();

        dto.setId(mission.getId());
        dto.setStatus(mission.getStatus());
        dto.setNotes(mission.getNotes());
        dto.setStartedAt(mission.getStartedAt());
        dto.setCompletedAt(mission.getCompletedAt());

        if (mission.getRescueTeam() != null) {
            dto.setRescueTeamId(mission.getRescueTeam().getId());
        }

        if (mission.getVehicle() != null) {
            dto.setVehicleId(mission.getVehicle().getId());
        }

        if (mission.getLocation() != null) {
            dto.setLocationId(mission.getLocation().getId());
        }

        if (mission.getOperationTask() != null) {
            dto.setOperationTaskId(mission.getOperationTask().getId());
        }

        dto.setCreatedAt(mission.getCreatedAt());
        dto.setUpdatedAt(mission.getUpdatedAt());

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(RescueMission mission, RescueMissionUpdateDTO dto) {

        if (dto.getStatus() != null) {
            mission.setStatus(dto.getStatus());
        }

        if (dto.getNotes() != null) {
            mission.setNotes(dto.getNotes());
        }

        if (dto.getStartedAt() != null) {
            mission.setStartedAt(dto.getStartedAt());
        }

        if (dto.getCompletedAt() != null) {
            mission.setCompletedAt(dto.getCompletedAt());
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            mission.setRescueTeam(team);
        }

        if (dto.getVehicleId() != null) {
            RescueVehicle vehicle = new RescueVehicle();
            vehicle.setId(dto.getVehicleId());
            mission.setVehicle(vehicle);
        }

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            mission.setLocation(location);
        }

        if (dto.getOperationTaskId() != null) {
            OperationTask task = new OperationTask();
            task.setId(dto.getOperationTaskId());
            mission.setOperationTask(task);
        }
    }


    public List<RescueMissionResponseDTO> toResponseList(List<RescueMission> missions) {
        return missions.stream()
                .map(this::toResponse)
                .toList();
    }
}