package lk.ijse.drras.controller.resource;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.resource.resourcerequest.*;
import lk.ijse.drras.service.resource.ResourceRequestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/resource-requests")
@RequiredArgsConstructor
public class ResourceRequestController {

    private final ResourceRequestService service;

    //Create resource request
    @PostMapping
    public ResourceRequestResponseDTO create(
            @Valid @RequestBody ResourceRequestCreateDTO dto
    ) {
        return service.createResourceRequest(dto);
    }

    //Update resource request
    @PutMapping("/{id}")
    public ResourceRequestResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody ResourceRequestUpdateDTO dto
    ) {
        return service.updateResourceRequest(id, dto);
    }

    //Get one request
    @GetMapping("/{id}")
    public ResourceRequestResponseDTO get(
            @PathVariable String id
    ) {
        return service.getResourceRequest(id);
    }

    //Get all requests
    @GetMapping
    public List<ResourceRequestResponseDTO> getAll() {
        return service.getAllResourceRequests();
    }

    //Delete request
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        service.deleteResourceRequest(id);
    }
}