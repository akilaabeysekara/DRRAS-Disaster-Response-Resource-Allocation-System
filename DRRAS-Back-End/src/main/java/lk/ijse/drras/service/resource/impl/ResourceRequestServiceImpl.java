package lk.ijse.drras.service.resource.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.resource.resourcerequest.*;
import lk.ijse.drras.entity.resource.ResourceRequest;
import lk.ijse.drras.mapper.resource.ResourceRequestMapper;
import lk.ijse.drras.repository.resource.ResourceRequestRepository;
import lk.ijse.drras.service.resource.ResourceRequestService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResourceRequestServiceImpl implements ResourceRequestService {

    private final ResourceRequestRepository repository;
    private final ResourceRequestMapper mapper;
    private final IdGenerator idGenerator;

    //Create resource request
    @Override
    public ResourceRequestResponseDTO createResourceRequest(ResourceRequestCreateDTO dto) {

        ResourceRequest entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("resource_request", "RRQ"));

        ResourceRequest saved = repository.save(entity);

        return mapper.toResponseDTO(saved);
    }

    //Update resource request
    @Override
    public ResourceRequestResponseDTO updateResourceRequest(String id, ResourceRequestUpdateDTO dto) {

        ResourceRequest entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource request not found"));

        //Update fields
        mapper.updateEntity(dto, entity);

        ResourceRequest updated = repository.save(entity);

        return mapper.toResponseDTO(updated);
    }

    //Get single request
    @Override
    public ResourceRequestResponseDTO getResourceRequest(String id) {

        ResourceRequest entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource request not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all requests
    @Override
    public List<ResourceRequestResponseDTO> getAllResourceRequests() {

        List<ResourceRequest> list = repository.findAll();

        return mapper.toResponseDTOList(list);
    }

    //Delete resource request
    @Override
    public void deleteResourceRequest(String id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException("Resource request not found");
        }

        repository.deleteById(id);
    }
}