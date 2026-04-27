package lk.ijse.drras.service;

import lk.ijse.drras.dto.ResourceDTO;

import java.util.List;

public interface ResourceService {

    ResourceDTO createResource(ResourceDTO dto);

    ResourceDTO updateResource(String id, ResourceDTO dto);

    ResourceDTO getResourceById(String id);

    List<ResourceDTO> getAllResources();

    void deleteResource(String id);
}