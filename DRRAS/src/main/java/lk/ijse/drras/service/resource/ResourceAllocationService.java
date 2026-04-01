package lk.ijse.drras.service.resource;

import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationCreateDTO;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationUpdateDTO;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationResponseDTO;

import java.util.List;

public interface ResourceAllocationService {

    //Create resource allocation
    ResourceAllocationResponseDTO create(ResourceAllocationCreateDTO dto);

    //Update resource allocation
    ResourceAllocationResponseDTO update(String id, ResourceAllocationUpdateDTO dto);

    //Get resource allocation by id
    ResourceAllocationResponseDTO getById(String id);

    //Get all allocations
    List<ResourceAllocationResponseDTO> getAll();

    //Delete allocation
    void delete(String id);

}