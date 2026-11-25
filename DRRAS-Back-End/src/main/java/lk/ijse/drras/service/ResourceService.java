package lk.ijse.drras.service;

import lk.ijse.drras.dto.ResourceDTO;

import java.util.List;
import java.util.UUID;

public interface ResourceService {

    ResourceDTO createResource(ResourceDTO dto);

    ResourceDTO updateResource(UUID id, ResourceDTO dto);

    ResourceDTO getResourceById(UUID id);

    List<ResourceDTO> getAllResources();

    void deleteResource(UUID id);
}