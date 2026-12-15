package lk.ijse.drras.service.resource;

import lk.ijse.drras.dto.ResourceDTO;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.service.resource.ResourceService;
import lk.ijse.drras.util.PageResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;
    private final InventoryRepository inventoryRepository;

    //Create resource
    @Override
    public ResourceDTO createResource(ResourceDTO dto) {

        Resource resource = new Resource();

        resource.setName(dto.getName());
        resource.setUnit(dto.getUnit());
        resource.setType(dto.getType());

        Resource savedResource = resourceRepository.save(resource);

        return convertToDTO(savedResource);
    }

    //Update resource
    @Override
    public ResourceDTO updateResource(UUID id, ResourceDTO dto) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        if (dto.getName() != null) {
            resource.setName(dto.getName());
        }

        if (dto.getUnit() != null) {
            resource.setUnit(dto.getUnit());
        }

        if (dto.getType() != null) {
            resource.setType(dto.getType());
        }

        Resource updatedResource = resourceRepository.save(resource);

        return convertToDTO(updatedResource);
    }

    //Get resource by ID
    @Override
    public ResourceDTO getResourceById(UUID id) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        return convertToDTO(resource);
    }

    //Get all resources
    @Override
    public List<ResourceDTO> getAllResources() {

        return resourceRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ResourceDTO> pageResources(Pageable pageable) {
        return PageResponse.of(resourceRepository.findAll(pageable), this::convertToDTO);
    }

    //Delete resource
    @Override
    @Transactional
    public void deleteResource(UUID id) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        if (inventoryRepository.existsByResource_Id(id)) {
            throw new ConflictException("Resource cannot be deleted while inventory records reference it");
        }

        resourceRepository.delete(resource);
    }

    //Convert Entity >>>> DTO
    private ResourceDTO convertToDTO(Resource resource) {

        ResourceDTO dto = new ResourceDTO();

        dto.setId(resource.getId().toString());
        dto.setName(resource.getName());
        dto.setUnit(resource.getUnit());
        dto.setType(resource.getType());
        dto.setCreatedAt(resource.getCreatedAt());
        dto.setUpdatedAt(resource.getUpdatedAt());

        return dto;
    }
}