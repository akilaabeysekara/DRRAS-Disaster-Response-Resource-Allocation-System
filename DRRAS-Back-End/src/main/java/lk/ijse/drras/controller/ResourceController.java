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
import lk.ijse.drras.util.SortFields;
import org.springframework.web.bind.annotation.RequestParam;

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
    public ResponseEntity<APIResponse<?>> getAllResources(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Resources retrieved successfully",
                Pages.list(page, size, sort, SortFields.RESOURCE, SortFields.ID,
                        resourceService::getAllResources,
                        resourceService::pageResources)
        ));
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