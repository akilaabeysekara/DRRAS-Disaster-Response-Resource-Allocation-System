package lk.ijse.drras.mapper.resource;

import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationCreateDTO;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationUpdateDTO;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationResponseDTO;
import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.disaster.RiskAssessment;
import lk.ijse.drras.entity.location.SupplyRoute;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.resource.Resource;
import lk.ijse.drras.entity.resource.ResourceAllocation;
import lk.ijse.drras.entity.resource.ResourceRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ResourceAllocationMapper {

    // CreateDTO >>>> Entity
    public ResourceAllocation toEntity(ResourceAllocationCreateDTO dto) {

        if (dto == null) {
            return null;
        }

        ResourceAllocation allocation = new ResourceAllocation();

        ResourceRequest request = new ResourceRequest();
        request.setId(dto.getResourceRequestId());
        allocation.setResourceRequest(request);

        OperationTask task = new OperationTask();
        task.setId(dto.getOperationTaskId());
        allocation.setOperationTask(task);

        if (dto.getRiskAssessmentId() != null) {
            RiskAssessment risk = new RiskAssessment();
            risk.setId(dto.getRiskAssessmentId());
            allocation.setRiskAssessment(risk);
        }

        Resource resource = new Resource();
        resource.setId(dto.getResourceId());
        allocation.setResource(resource);

        RescueTeam team = new RescueTeam();
        team.setId(dto.getRescueTeamId());
        allocation.setRescueTeam(team);

        if (dto.getReliefCenterId() != null) {
            ReliefCenter center = new ReliefCenter();
            center.setId(dto.getReliefCenterId());
            allocation.setReliefCenter(center);
        }

        if (dto.getSupplyRouteId() != null) {
            SupplyRoute route = new SupplyRoute();
            route.setId(dto.getSupplyRouteId());
            allocation.setSupplyRoute(route);
        }

        allocation.setAllocatedQuantity(dto.getAllocatedQuantity());
        allocation.setStatus(dto.getStatus());
        allocation.setAllocatedAt(dto.getAllocatedAt());
        allocation.setNotes(dto.getNotes());

        return allocation;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(ResourceAllocation entity, ResourceAllocationUpdateDTO dto) {

        if (entity == null || dto == null) {
            return;
        }

        entity.setAllocatedQuantity(dto.getAllocatedQuantity());
        entity.setStatus(dto.getStatus());
        entity.setAllocatedAt(dto.getAllocatedAt());
        entity.setNotes(dto.getNotes());
    }

    // Entity >>>> ResponseDTO
    public ResourceAllocationResponseDTO toResponseDTO(ResourceAllocation entity) {

        if (entity == null) {
            return null;
        }

        ResourceAllocationResponseDTO dto = new ResourceAllocationResponseDTO();

        dto.setId(entity.getId());

        if (entity.getResourceRequest() != null) {
            dto.setResourceRequestId(entity.getResourceRequest().getId());
        }

        if (entity.getOperationTask() != null) {
            dto.setOperationTaskId(entity.getOperationTask().getId());
        }

        if (entity.getRiskAssessment() != null) {
            dto.setRiskAssessmentId(entity.getRiskAssessment().getId());
        }

        if (entity.getResource() != null) {
            dto.setResourceId(entity.getResource().getId());
        }

        if (entity.getRescueTeam() != null) {
            dto.setRescueTeamId(entity.getRescueTeam().getId());
        }

        if (entity.getReliefCenter() != null) {
            dto.setReliefCenterId(entity.getReliefCenter().getId());
        }

        if (entity.getSupplyRoute() != null) {
            dto.setSupplyRouteId(entity.getSupplyRoute().getId());
        }

        dto.setAllocatedQuantity(entity.getAllocatedQuantity());
        dto.setStatus(entity.getStatus());
        dto.setAllocatedAt(entity.getAllocatedAt());
        dto.setNotes(entity.getNotes());

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    // Entity List >>>> ResponseDTO List
    public List<ResourceAllocationResponseDTO> toResponseDTOList(List<ResourceAllocation> entities) {

        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}