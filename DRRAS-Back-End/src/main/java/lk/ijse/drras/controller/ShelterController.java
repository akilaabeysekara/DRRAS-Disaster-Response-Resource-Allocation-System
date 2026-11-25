package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.ShelterDTO;
import lk.ijse.drras.service.ShelterService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shelters")
@RequiredArgsConstructor
public class ShelterController {

    private final ShelterService shelterService;

    //Create
    @PostMapping
    public ResponseEntity<APIResponse<ShelterDTO>> createShelter(@Valid @RequestBody ShelterDTO dto) {

        ShelterDTO created = shelterService.createShelter(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Shelter created successfully",
                        created
                )
        );
    }

    //Update
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<ShelterDTO>> updateShelter(
            @PathVariable UUID id,
            @Valid @RequestBody ShelterDTO dto) {

        ShelterDTO updated = shelterService.updateShelter(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Shelter updated successfully",
                        updated
                )
        );
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<ShelterDTO>> getShelterById(@PathVariable UUID id) {

        ShelterDTO dto = shelterService.getShelterById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Shelter retrieved successfully",
                        dto
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<List<ShelterDTO>>> getAllShelters() {

        List<ShelterDTO> list = shelterService.getAllShelters();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Shelters retrieved successfully",
                        list
                )
        );
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteShelter(@PathVariable UUID id) {

        shelterService.deleteShelter(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Shelter deleted successfully",
                        null
                )
        );
    }
}