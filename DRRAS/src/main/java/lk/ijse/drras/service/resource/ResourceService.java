package lk.ijse.drras.service.resource;

import lk.ijse.drras.dto.resource.resource.ResourceCreateDTO;
import lk.ijse.drras.dto.resource.resource.ResourceResponseDTO;
import lk.ijse.drras.dto.resource.resource.ResourceUpdateDTO;

import java.util.List;

public interface ResourceService {

    //Create new resource
    ResourceResponseDTO create(ResourceCreateDTO dto);

    //Get resource by id
    ResourceResponseDTO getById(String id);

    //Get all resources
    List<ResourceResponseDTO> getAll();

    //Update resource
    ResourceResponseDTO update(String id, ResourceUpdateDTO dto);

    //Delete resource
    void delete(String id);
}