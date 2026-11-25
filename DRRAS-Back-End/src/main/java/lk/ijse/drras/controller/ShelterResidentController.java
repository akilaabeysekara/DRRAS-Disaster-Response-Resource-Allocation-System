package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.ShelterResidentDTO;
import lk.ijse.drras.service.ShelterResidentService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shelter-residents")
@RequiredArgsConstructor
public class ShelterResidentController {

    private final ShelterResidentService shelterResidentService;

    //Create (check-in)
    @PostMapping
    public ResponseEntity<APIResponse<ShelterResidentDTO>> create(@Valid @RequestBody ShelterResidentDTO dto) {

        ShelterResidentDTO created = shelterResidentService.createShelterResident(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Resident checked in successfully",
                        created
                )
        );
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<ShelterResidentDTO>> getById(@PathVariable UUID id) {

        ShelterResidentDTO dto = shelterResidentService.getShelterResidentById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Resident retrieved successfully",
                        dto
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<List<ShelterResidentDTO>>> getAll() {

        List<ShelterResidentDTO> list = shelterResidentService.getAllShelterResidents();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Residents retrieved successfully",
                        list
                )
        );
    }

    //Delete (check-out)
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> delete(@PathVariable UUID id) {

        shelterResidentService.deleteShelterResident(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Resident checked out successfully",
                        null
                )
        );
    }
}