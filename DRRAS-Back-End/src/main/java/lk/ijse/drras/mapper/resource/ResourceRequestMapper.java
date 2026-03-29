package lk.ijse.drras.mapper.resource;

import lk.ijse.drras.dto.resource.resourcerequest.ResourceRequestInternalDTO;
import lk.ijse.drras.dto.resource.resourcerequest.ResourceRequestCreateDTO;
import lk.ijse.drras.dto.resource.resourcerequest.ResourceRequestUpdateDTO;
import lk.ijse.drras.dto.resource.resourcerequest.ResourceRequestResponseDTO;
import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.resource.Resource;
import lk.ijse.drras.entity.resource.ResourceRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ResourceRequestMapper {

    // RequestDTO >>>> Entity

    public ResourceRequest toEntity(ResourceRequestCreateDTO dto) {

        if (dto == null) return null;

        ResourceRequest entity = new ResourceRequest();

        entity.setRequestedQuantity(dto.getRequestedQuantity());
        entity.setReason(dto.getReason());

        if (dto.getResourceId() != null) {
            Resource resource = new Resource();
            resource.setId(dto.getResourceId());
            entity.setResource(resource);
        }

        if (dto.getReliefCenterId() != null) {
            ReliefCenter center = new ReliefCenter();
            center.setId(dto.getReliefCenterId());
            entity.setReliefCenter(center);
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            entity.setRescueTeam(team);
        }

        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = new DisasterZone();
            zone.setId(dto.getDisasterZoneId());
            entity.setDisasterZone(zone);
        }

        if (dto.getOperationTaskId() != null) {
            OperationTask task = new OperationTask();
            task.setId(dto.getOperationTaskId());
            entity.setOperationTask(task);
        }

        return entity;
    }


    // Entity >>>> ResponseDTO

    public ResourceRequestResponseDTO toResponseDTO(ResourceRequest entity) {

        if (entity == null) return null;

        ResourceRequestResponseDTO dto = new ResourceRequestResponseDTO();

        dto.setId(entity.getId());
        dto.setRequestedQuantity(entity.getRequestedQuantity());
        dto.setReason(entity.getReason());

        if (entity.getResource() != null)
            dto.setResourceId(entity.getResource().getId());

        if (entity.getReliefCenter() != null)
            dto.setReliefCenterId(entity.getReliefCenter().getId());

        if (entity.getRescueTeam() != null)
            dto.setRescueTeamId(entity.getRescueTeam().getId());

        if (entity.getDisasterZone() != null)
            dto.setDisasterZoneId(entity.getDisasterZone().getId());

        if (entity.getOperationTask() != null)
            dto.setOperationTaskId(entity.getOperationTask().getId());

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }


    // Entity >>>> Internal DTO

    public ResourceRequestInternalDTO toDTO(ResourceRequest entity) {

        if (entity == null) return null;

        ResourceRequestInternalDTO dto = new ResourceRequestInternalDTO();

        dto.setId(entity.getId());
        dto.setRequestedQuantity(entity.getRequestedQuantity());
        dto.setReason(entity.getReason());

        if (entity.getResource() != null)
            dto.setResourceId(entity.getResource().getId());

        if (entity.getReliefCenter() != null)
            dto.setReliefCenterId(entity.getReliefCenter().getId());

        if (entity.getRescueTeam() != null)
            dto.setRescueTeamId(entity.getRescueTeam().getId());

        if (entity.getDisasterZone() != null)
            dto.setDisasterZoneId(entity.getDisasterZone().getId());

        if (entity.getOperationTask() != null)
            dto.setOperationTaskId(entity.getOperationTask().getId());

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(ResourceRequestUpdateDTO dto, ResourceRequest entity) {

        if (dto == null || entity == null) return;

        if (dto.getRequestedQuantity() != null)
            entity.setRequestedQuantity(dto.getRequestedQuantity());

        if (dto.getReason() != null)
            entity.setReason(dto.getReason());
    }


    public List<ResourceRequestResponseDTO> toResponseDTOList(List<ResourceRequest> entities) {

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}