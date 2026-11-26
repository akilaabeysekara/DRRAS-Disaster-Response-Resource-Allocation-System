package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.DisasterEventDTO;
import lk.ijse.drras.dto.DisasterEventHistoryDTO;
import lk.ijse.drras.service.DisasterEventService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/disaster-events")
@RequiredArgsConstructor
public class DisasterEventController {
    private final DisasterEventService disasterEventService;

    //Create disaster event
    @PostMapping
    public ResponseEntity<APIResponse<DisasterEventDTO>> createDisasterEvent(@Valid @RequestBody DisasterEventDTO dto) {

        DisasterEventDTO createdDisasterEvent = disasterEventService.createDisasterEvent(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster event created successfully",
                        createdDisasterEvent
                )
        );
    }

    //Update disaster event
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<DisasterEventDTO>> updateDisasterEvent(
            @PathVariable UUID id,
            @Valid @RequestBody DisasterEventDTO dto) {

        DisasterEventDTO updatedDisasterEvent = disasterEventService.updateDisasterEvent(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster event updated successfully",
                        updatedDisasterEvent
                )
        );
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<APIResponse<List<DisasterEventHistoryDTO>>> getEvents(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Disaster event history retrieved successfully",
                disasterEventService.getEvents(id)
        ));
    }

    //Get disaster event by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<DisasterEventDTO>> getDisasterEventById(@PathVariable UUID id) {

        DisasterEventDTO disasterEvent = disasterEventService.getDisasterEventById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster event retrieved successfully",
                        disasterEvent
                )
        );
    }

    //Get all disaster events
    @GetMapping
    public ResponseEntity<APIResponse<List<DisasterEventDTO>>> getAllDisasterEvents() {

        List<DisasterEventDTO> disasterEvents = disasterEventService.getAllDisasterEvents();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster events retrieved successfully",
                        disasterEvents
                )
        );
    }

    //Get active disaster events
    @GetMapping("/active")
    public ResponseEntity<APIResponse<List<DisasterEventDTO>>> getActiveDisasterEvents() {

        List<DisasterEventDTO> activeDisasterEvents = disasterEventService.getActiveDisasterEvents();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Active disaster events retrieved successfully",
                        activeDisasterEvents
                )
        );
    }

    //Delete disaster event
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteDisasterEvent(@PathVariable UUID id) {

        disasterEventService.deleteDisasterEvent(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Disaster event deleted successfully",
                        null
                )
        );
    }
}