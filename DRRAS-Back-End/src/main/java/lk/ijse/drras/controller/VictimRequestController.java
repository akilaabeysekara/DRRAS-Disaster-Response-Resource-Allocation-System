package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.EmergencyRegistrationDTO;
import lk.ijse.drras.dto.VictimRequestDTO;
import lk.ijse.drras.dto.VictimRequestEventDTO;
import lk.ijse.drras.service.VictimRequestService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/victim-requests")
@RequiredArgsConstructor
public class VictimRequestController {

    private final VictimRequestService victimRequestService;

    //Create victim request
    @PostMapping
    public ResponseEntity<APIResponse<VictimRequestDTO>> createVictimRequest(@Valid @RequestBody VictimRequestDTO dto) {

        VictimRequestDTO createdVictimRequest = victimRequestService.createVictimRequest(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Victim request created successfully",
                        createdVictimRequest
                )
        );
    }

    @PostMapping("/emergency")
    public ResponseEntity<APIResponse<VictimRequestDTO>> registerEmergency(
            @Valid @RequestBody EmergencyRegistrationDTO dto) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Emergency registration created successfully",
                victimRequestService.registerEmergency(dto)
        ));
    }

    @GetMapping("/located")
    public ResponseEntity<APIResponse<List<VictimRequestDTO>>> getLocatedVictimRequests() {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Located victim requests retrieved successfully",
                victimRequestService.getLocatedVictimRequests()
        ));
    }

    //Update victim request
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<VictimRequestDTO>> updateVictimRequest(
            @PathVariable UUID id,
            @Valid @RequestBody VictimRequestDTO dto) {

        VictimRequestDTO updatedVictimRequest = victimRequestService.updateVictimRequest(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Victim request updated successfully",
                        updatedVictimRequest
                )
        );
    }

    //Open requests, highest priority first
    @GetMapping("/open")
    public ResponseEntity<APIResponse<List<VictimRequestDTO>>> getOpenVictimRequestsByPriority() {

        List<VictimRequestDTO> victimRequests = victimRequestService.getOpenVictimRequestsByPriority();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Open victim requests retrieved successfully",
                        victimRequests
                )
        );
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<APIResponse<List<VictimRequestEventDTO>>> getEvents(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Victim request history retrieved successfully",
                victimRequestService.getEvents(id)
        ));
    }

    //Get victim request by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<VictimRequestDTO>> getVictimRequestById(@PathVariable UUID id) {

        VictimRequestDTO victimRequest = victimRequestService.getVictimRequestById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Victim request retrieved successfully",
                        victimRequest
                )
        );
    }

    //Get all victim requests
    @GetMapping
    public ResponseEntity<APIResponse<List<VictimRequestDTO>>> getAllVictimRequests() {

        List<VictimRequestDTO> victimRequests = victimRequestService.getAllVictimRequests();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Victim requests retrieved successfully",
                        victimRequests
                )
        );
    }

    //Delete victim request
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteVictimRequest(@PathVariable UUID id) {

        victimRequestService.deleteVictimRequest(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Victim request deleted successfully",
                        null
                )
        );
    }
}