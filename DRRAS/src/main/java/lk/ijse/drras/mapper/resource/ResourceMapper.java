package lk.ijse.drras.mapper.resource;

import lk.ijse.drras.dto.resource.resource.ResourceInternalDTO;
import lk.ijse.drras.dto.resource.resource.ResourceCreateDTO;
import lk.ijse.drras.dto.resource.resource.ResourceUpdateDTO;
import lk.ijse.drras.dto.resource.resource.ResourceResponseDTO;
import lk.ijse.drras.entity.resource.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ResourceMapper {

    // RequestDTO >>> Entity
    public Resource toEntity(ResourceCreateDTO dto) {

        Resource resource = new Resource();

        resource.setResourceName(dto.getResourceName());
        resource.setResourceType(dto.getResourceType());
        resource.setUnit(dto.getUnit());

        return resource;
    }


    // Entity >>> ResponseDTO
    public ResourceResponseDTO toResponse(Resource resource) {

        ResourceResponseDTO dto = new ResourceResponseDTO();

        dto.setId(resource.getId());
        dto.setResourceName(resource.getResourceName());
        dto.setResourceType(resource.getResourceType());
        dto.setUnit(resource.getUnit());
        dto.setVersion(resource.getVersion());

        return dto;
    }


    // Entity >>> Internal DTO
    public ResourceInternalDTO toDTO(Resource resource) {

        ResourceInternalDTO dto = new ResourceInternalDTO();

        dto.setId(resource.getId());
        dto.setResourceName(resource.getResourceName());
        dto.setResourceType(resource.getResourceType());
        dto.setUnit(resource.getUnit());
        dto.setVersion(resource.getVersion());

        return dto;
    }


    // UpdateDTO >>> Entity
    public void updateEntity(Resource resource, ResourceUpdateDTO dto) {

        if (dto.getResourceName() != null) {
            resource.setResourceName(dto.getResourceName());
        }

        if (dto.getResourceType() != null) {
            resource.setResourceType(dto.getResourceType());
        }

        if (dto.getUnit() != null) {
            resource.setUnit(dto.getUnit());
        }

        if (dto.getVersion() != null) {
            resource.setVersion(dto.getVersion());
        }
    }


    public List<ResourceResponseDTO> toResponseList(List<Resource> resources) {
        return resources.stream()
                .map(this::toResponse)
                .toList();
    }
}