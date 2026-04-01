package lk.ijse.drras.service.resource.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.resource.resource.ResourceCreateDTO;
import lk.ijse.drras.dto.resource.resource.ResourceResponseDTO;
import lk.ijse.drras.dto.resource.resource.ResourceUpdateDTO;
import lk.ijse.drras.entity.resource.Resource;
import lk.ijse.drras.mapper.resource.ResourceMapper;
import lk.ijse.drras.repository.resource.ResourceRepository;
import lk.ijse.drras.service.resource.ResourceService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository repository;
    private final ResourceMapper mapper;
    private final IdGenerator idGenerator;


    //Create new resource
    @Override
    public ResourceResponseDTO create(ResourceCreateDTO dto) {

        Resource resource = mapper.toEntity(dto);

        //Generate resource ID
        resource.setId(idGenerator.generate("resource","RES"));

        Resource saved = repository.save(resource);

        return mapper.toResponse(saved);
    }


    //Get resource by id
    @Override
    public ResourceResponseDTO getById(String id) {

        Resource resource = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        return mapper.toResponse(resource);
    }


    //Get all resources
    @Override
    public List<ResourceResponseDTO> getAll() {

        return mapper.toResponseList(repository.findAll());
    }


    //Update resource
    @Override
    public ResourceResponseDTO update(String id, ResourceUpdateDTO dto) {

        Resource resource = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        mapper.updateEntity(resource, dto);

        Resource updated = repository.save(resource);

        return mapper.toResponse(updated);
    }


    //Delete resource
    @Override
    public void delete(String id) {

        Resource resource = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        repository.delete(resource);
    }
}