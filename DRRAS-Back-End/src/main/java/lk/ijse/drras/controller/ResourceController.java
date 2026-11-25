package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.ResourceDTO;
import lk.ijse.drras.service.ResourceService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    //Create resource
    @PostMapping
    public ResponseEntity<APIResponse<ResourceDTO>> createResource(@Valid @RequestBody ResourceDTO dto) {

        ResourceDTO createdResource = resourceService.createResource(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Resource created successfully",
                        createdResource
                )
        );
    }

    //Update resource
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<ResourceDTO>> updateResource(
            @PathVariable UUID id,
            @Valid @RequestBody ResourceDTO dto) {

        ResourceDTO updatedResource = resourceService.updateResource(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Resource updated successfully",
                        updatedResource
                )
        );
    }

    //Get resource by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<ResourceDTO>> getResourceById(@PathVariable UUID id) {

        ResourceDTO resource = resourceService.getResourceById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Resource retrieved successfully",
                        resource
                )
        );
    }

    //Get all resources
    @GetMapping
    public ResponseEntity<APIResponse<List<ResourceDTO>>> getAllResources() {

        List<ResourceDTO> resources = resourceService.getAllResources();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Resources retrieved successfully",
                        resources
                )
        );
    }

    //Delete resource
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteResource(@PathVariable UUID id) {

        resourceService.deleteResource(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Resource deleted successfully",
                        null
                )
        );
    }
}