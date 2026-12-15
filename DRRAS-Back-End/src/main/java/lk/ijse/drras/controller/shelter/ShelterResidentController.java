package lk.ijse.drras.controller.shelter;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.shelter.ShelterResidentDTO;
import lk.ijse.drras.dto.shelter.ShelterResidentEventDTO;
import lk.ijse.drras.dto.shelter.ShelterTransferDTO;
import lk.ijse.drras.service.shelter.ShelterResidentService;
import lk.ijse.drras.util.APIResponse;
import lk.ijse.drras.util.SortFields;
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

    @PostMapping
    public ResponseEntity<APIResponse<ShelterResidentDTO>> create(@Valid @RequestBody ShelterResidentDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Resident checked in successfully",
                shelterResidentService.createShelterResident(dto)
        ));
    }

    @PostMapping("/{id}/check-out")
    public ResponseEntity<APIResponse<ShelterResidentDTO>> checkOut(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Resident checked out successfully",
                shelterResidentService.checkOut(id)
        ));
    }

    @PostMapping("/{id}/transfer")
    public ResponseEntity<APIResponse<ShelterResidentDTO>> transfer(
            @PathVariable UUID id,
            @Valid @RequestBody ShelterTransferDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Resident transferred successfully",
                shelterResidentService.transfer(id, UUID.fromString(dto.getShelterId()))
        ));
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<APIResponse<List<ShelterResidentEventDTO>>> getEvents(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Accommodation history retrieved successfully",
                shelterResidentService.getEvents(id)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<ShelterResidentDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Resident retrieved successfully",
                shelterResidentService.getShelterResidentById(id)
        ));
    }

    @GetMapping
    public ResponseEntity<APIResponse<?>> search(
            @RequestParam(required = false) UUID shelterId,
            @RequestParam(required = false) UUID victimRequestId,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Residents retrieved successfully",
                Pages.list(page, size, sort, SortFields.SHELTER_RESIDENT, SortFields.CHECK_IN,
                        () -> shelterResidentService.search(shelterId, victimRequestId, activeOnly),
                        pageable -> shelterResidentService.pageSearch(shelterId, victimRequestId, activeOnly, pageable))
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> delete(@PathVariable UUID id) {
        shelterResidentService.deleteShelterResident(id);
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Resident deleted successfully",
                null
        ));
    }
}
