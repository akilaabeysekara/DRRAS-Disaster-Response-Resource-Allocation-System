package lk.ijse.drras.controller.resource;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationCreateDTO;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationUpdateDTO;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationResponseDTO;
import lk.ijse.drras.service.resource.ResourceAllocationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resource-allocations")
@RequiredArgsConstructor
public class ResourceAllocationController {

    private final ResourceAllocationService service;

    //Create allocation
    @PostMapping
    public ResourceAllocationResponseDTO create(
            @Valid @RequestBody ResourceAllocationCreateDTO dto
    ){
        return service.create(dto);
    }

    //Update allocation
    @PutMapping("/{id}")
    public ResourceAllocationResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody ResourceAllocationUpdateDTO dto
    ){
        return service.update(id, dto);
    }

    //Get allocation by id
    @GetMapping("/{id}")
    public ResourceAllocationResponseDTO getById(
            @PathVariable String id
    ){
        return service.getById(id);
    }

    //Get all allocations
    @GetMapping
    public List<ResourceAllocationResponseDTO> getAll(){
        return service.getAll();
    }

    //Delete allocation
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        service.delete(id);
    }
}