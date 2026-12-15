package lk.ijse.drras.controller.victim;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.victim.EmergencyRegistrationDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.dto.victim.VictimRequestEventDTO;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestParam;
import lk.ijse.drras.util.SortFields;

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
    public ResponseEntity<APIResponse<?>> getOpenVictimRequestsByPriority(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Open victim requests retrieved successfully",
                Pages.fixed(page, size, sort, victimRequestService::getOpenVictimRequestsByPriority)
        ));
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
    public ResponseEntity<APIResponse<?>> getAllVictimRequests(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Victim requests retrieved successfully",
                Pages.list(page, size, sort, SortFields.VICTIM_REQUEST, SortFields.ID,
                        victimRequestService::getAllVictimRequests,
                        victimRequestService::pageVictimRequests)
        ));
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