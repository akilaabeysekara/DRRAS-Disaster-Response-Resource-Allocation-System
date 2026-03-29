package lk.ijse.drras.service;

import lk.ijse.drras.dto.resource.resource.ResourceCreateDTO;
import lk.ijse.drras.dto.resource.resource.ResourceResponseDTO;


import java.util.List;

public interface ResourceService {

    ResourceResponseDTO createResource(ResourceCreateDTO dto);

    ResourceResponseDTO getResource(String id);

    List<ResourceResponseDTO> getAllResources();

}