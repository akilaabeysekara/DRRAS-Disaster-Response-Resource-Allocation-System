package lk.ijse.drras.service.resource;

import lk.ijse.drras.dto.ResourceDTO;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ResourceService {

    ResourceDTO createResource(ResourceDTO dto);

    ResourceDTO updateResource(UUID id, ResourceDTO dto);

    ResourceDTO getResourceById(UUID id);

    List<ResourceDTO> getAllResources();

    PageResponse<ResourceDTO> pageResources(Pageable pageable);

    void deleteResource(UUID id);
}