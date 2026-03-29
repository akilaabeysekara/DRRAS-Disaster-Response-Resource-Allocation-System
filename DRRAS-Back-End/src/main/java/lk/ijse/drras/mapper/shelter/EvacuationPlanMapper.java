package lk.ijse.drras.mapper.shelter;

import lk.ijse.drras.dto.shelter.evacuationplan.*;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.shelter.EvacuationPlan;
import lk.ijse.drras.entity.shelter.Shelter;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EvacuationPlanMapper {

    // CreateDTO >>>> Entity
    public EvacuationPlan toEntity(EvacuationPlanCreateDTO dto) {

        EvacuationPlan entity = new EvacuationPlan();

        entity.setPlanName(dto.getPlanName());
        entity.setEvacuationStrategy(dto.getEvacuationStrategy());
        entity.setEstimatedPeople(dto.getEstimatedPeople());
        entity.setActive(dto.getActive());

        DisasterZone disasterZone = new DisasterZone();
        disasterZone.setId(dto.getDisasterZoneId());
        entity.setDisasterZone(disasterZone);

        RescueTeam rescueTeam = new RescueTeam();
        rescueTeam.setId(dto.getRescueTeamId());
        entity.setRescueTeam(rescueTeam);

        OperationTask operationTask = new OperationTask();
        operationTask.setId(dto.getOperationTaskId());
        entity.setOperationTask(operationTask);

        return entity;
    }


    // Entity >>>> ResponseDTO
    public EvacuationPlanResponseDTO toResponseDTO(EvacuationPlan entity) {

        EvacuationPlanResponseDTO dto = new EvacuationPlanResponseDTO();

        dto.setId(entity.getId());
        dto.setPlanName(entity.getPlanName());
        dto.setEvacuationStrategy(entity.getEvacuationStrategy());
        dto.setEstimatedPeople(entity.getEstimatedPeople());
        dto.setActive(entity.getActive());

        if (entity.getDisasterZone() != null) {
            dto.setDisasterZoneId(entity.getDisasterZone().getId());
        }

        if (entity.getRescueTeam() != null) {
            dto.setRescueTeamId(entity.getRescueTeam().getId());
        }

        if (entity.getOperationTask() != null) {
            dto.setOperationTaskId(entity.getOperationTask().getId());
        }

        if (entity.getShelters() != null) {
            dto.setShelterIds(
                    entity.getShelters()
                            .stream()
                            .map(Shelter::getId)
                            .collect(Collectors.toList())
            );
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }


    // Entity >>>> InternalDTO
    public EvacuationPlanInternalDTO toInternalDTO(EvacuationPlan entity) {

        EvacuationPlanInternalDTO dto = new EvacuationPlanInternalDTO();

        dto.setId(entity.getId());
        dto.setPlanName(entity.getPlanName());
        dto.setEvacuationStrategy(entity.getEvacuationStrategy());
        dto.setEstimatedPeople(entity.getEstimatedPeople());
        dto.setActive(entity.getActive());

        if (entity.getDisasterZone() != null) {
            dto.setDisasterZoneId(entity.getDisasterZone().getId());
        }

        if (entity.getRescueTeam() != null) {
            dto.setRescueTeamId(entity.getRescueTeam().getId());
        }

        if (entity.getOperationTask() != null) {
            dto.setOperationTaskId(entity.getOperationTask().getId());
        }

        return dto;
    }


    // UpdateDTO >>>> Entity
    public void updateEntity(EvacuationPlanUpdateDTO dto, EvacuationPlan entity) {

        if (dto.getPlanName() != null) {
            entity.setPlanName(dto.getPlanName());
        }

        if (dto.getEvacuationStrategy() != null) {
            entity.setEvacuationStrategy(dto.getEvacuationStrategy());
        }

        if (dto.getEstimatedPeople() != null) {
            entity.setEstimatedPeople(dto.getEstimatedPeople());
        }

        if (dto.getActive() != null) {
            entity.setActive(dto.getActive());
        }

        if (dto.getDisasterZoneId() != null) {
            DisasterZone disasterZone = new DisasterZone();
            disasterZone.setId(dto.getDisasterZoneId());
            entity.setDisasterZone(disasterZone);
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam rescueTeam = new RescueTeam();
            rescueTeam.setId(dto.getRescueTeamId());
            entity.setRescueTeam(rescueTeam);
        }

        if (dto.getOperationTaskId() != null) {
            OperationTask operationTask = new OperationTask();
            operationTask.setId(dto.getOperationTaskId());
            entity.setOperationTask(operationTask);
        }
    }


    // Entity List >>>> ResponseDTO List
    public List<EvacuationPlanResponseDTO> toResponseDTOList(List<EvacuationPlan> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

}