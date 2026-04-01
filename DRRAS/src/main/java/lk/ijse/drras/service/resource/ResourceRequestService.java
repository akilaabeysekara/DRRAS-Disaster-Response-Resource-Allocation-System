package lk.ijse.drras.service.resource;

import lk.ijse.drras.dto.resource.resourcerequest.*;

import java.util.List;

public interface ResourceRequestService {

    //Create resource request
    ResourceRequestResponseDTO createResourceRequest(ResourceRequestCreateDTO dto);

    //Update resource request
    ResourceRequestResponseDTO updateResourceRequest(String id, ResourceRequestUpdateDTO dto);

    //Get single request
    ResourceRequestResponseDTO getResourceRequest(String id);

    //Get all requests
    List<ResourceRequestResponseDTO> getAllResourceRequests();

    //Delete request
    void deleteResourceRequest(String id);
}