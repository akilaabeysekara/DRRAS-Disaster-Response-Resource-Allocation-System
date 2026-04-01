package lk.ijse.drras.controller.resource;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.resource.resource.ResourceCreateDTO;
import lk.ijse.drras.dto.resource.resource.ResourceResponseDTO;
import lk.ijse.drras.dto.resource.resource.ResourceUpdateDTO;
import lk.ijse.drras.service.resource.ResourceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService service;


    //Create resource
    @PostMapping
    public ResourceResponseDTO create(@Valid @RequestBody ResourceCreateDTO dto) {
        return service.create(dto);
    }


    //Get resource by id
    @GetMapping("/{id}")
    public ResourceResponseDTO getById(@PathVariable String id) {
        return service.getById(id);
    }


    //Get all resources
    @GetMapping
    public List<ResourceResponseDTO> getAll() {
        return service.getAll();
    }


    //Update resource
    @PutMapping("/{id}")
    public ResourceResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody ResourceUpdateDTO dto) {

        return service.update(id, dto);
    }


    //Delete resource
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}