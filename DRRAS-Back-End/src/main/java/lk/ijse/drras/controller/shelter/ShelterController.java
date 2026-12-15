package lk.ijse.drras.controller.shelter;
import lk.ijse.drras.controller.Pages;
import lk.ijse.drras.controller.StaffView;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.shelter.PublicShelterDTO;
import lk.ijse.drras.dto.shelter.ShelterDTO;
import lk.ijse.drras.dto.shelter.ShelterEventDTO;
import lk.ijse.drras.dto.shelter.ShelterStatusUpdateDTO;
import lk.ijse.drras.service.shelter.ShelterService;
import lk.ijse.drras.util.APIResponse;
import lk.ijse.drras.util.SortFields;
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

    @PostMapping
    public ResponseEntity<APIResponse<ShelterDTO>> createShelter(@Valid @RequestBody ShelterDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Shelter created successfully",
                shelterService.createShelter(dto)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<ShelterDTO>> updateShelter(
            @PathVariable UUID id,
            @Valid @RequestBody ShelterDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Shelter updated successfully",
                shelterService.updateShelter(id, dto)
        ));
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<APIResponse<ShelterDTO>> changeStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ShelterStatusUpdateDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Shelter status updated successfully",
                shelterService.changeStatus(id, dto.getStatus())
        ));
    }

    @GetMapping("/available")
    public ResponseEntity<APIResponse<?>> getAvailableShelters(
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Integer people,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Available shelters retrieved successfully",
                StaffView.redact(Pages.fixed(page, size, sort, () -> shelterService.getAvailableShelters(
                        district, province, people, latitude, longitude, radiusKm)), PublicShelterDTO::from)
        ));
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<APIResponse<List<ShelterEventDTO>>> getEvents(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Shelter history retrieved successfully",
                shelterService.getEvents(id)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<?>> getShelterById(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Shelter retrieved successfully",
                StaffView.one(shelterService.getShelterById(id), PublicShelterDTO::from)
        ));
    }

    @GetMapping
    public ResponseEntity<APIResponse<?>> getAllShelters(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Shelters retrieved successfully",
                StaffView.redact(Pages.list(page, size, sort, SortFields.SHELTER, SortFields.ID,
                        shelterService::getAllShelters,
                        shelterService::pageShelters), PublicShelterDTO::from)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteShelter(@PathVariable UUID id) {
        shelterService.deleteShelter(id);
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Shelter deleted successfully",
                null
        ));
    }
}
