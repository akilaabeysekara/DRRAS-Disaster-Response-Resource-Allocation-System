package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.ResourceDTO;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.service.ResourceService;
import lk.ijse.drras.util.IdGenerator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;
    private final IdGenerator idGenerator;

    //Create resource
    @Override
    public ResourceDTO createResource(ResourceDTO dto) {

        Resource resource = new Resource();

        resource.setId(idGenerator.generate("resources", "RES"));
        resource.setName(dto.getName());
        resource.setUnit(dto.getUnit());
        resource.setType(dto.getType());

        Resource savedResource = resourceRepository.save(resource);

        return convertToDTO(savedResource);
    }

    //Update resource
    @Override
    public ResourceDTO updateResource(String id, ResourceDTO dto) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new CustomException("Resource not found"));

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
    public ResourceDTO getResourceById(String id) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new CustomException("Resource not found"));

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

    //Delete resource
    @Override
    public void deleteResource(String id) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new CustomException("Resource not found"));

        resourceRepository.delete(resource);
    }

    //Convert Entity >>>> DTO
    private ResourceDTO convertToDTO(Resource resource) {

        ResourceDTO dto = new ResourceDTO();

        dto.setId(resource.getId());
        dto.setName(resource.getName());
        dto.setUnit(resource.getUnit());
        dto.setType(resource.getType());
        dto.setCreatedAt(resource.getCreatedAt());
        dto.setUpdatedAt(resource.getUpdatedAt());

        return dto;
    }
}