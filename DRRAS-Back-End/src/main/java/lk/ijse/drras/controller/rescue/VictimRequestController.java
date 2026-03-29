package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestCreateDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestUpdateDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestResponseDTO;

import lk.ijse.drras.service.rescue.VictimRequestService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/victim-requests")
@CrossOrigin
@RequiredArgsConstructor
public class VictimRequestController {

    private final VictimRequestService victimRequestService;

    // CREATE REQUEST
    @PostMapping
    public ResponseEntity<VictimRequestResponseDTO> createRequest(
            @Valid @RequestBody VictimRequestCreateDTO dto) {

        VictimRequestResponseDTO response =
                victimRequestService.createRequest(dto);

        return ResponseEntity.ok(response);
    }

    // UPDATE REQUEST
    @PutMapping("/{id}")
    public ResponseEntity<VictimRequestResponseDTO> updateRequest(
            @PathVariable String id,
            @Valid @RequestBody VictimRequestUpdateDTO dto) {

        VictimRequestResponseDTO response =
                victimRequestService.updateRequest(id, dto);

        return ResponseEntity.ok(response);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<VictimRequestResponseDTO> getRequestById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                victimRequestService.getRequestById(id)
        );
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<VictimRequestResponseDTO>> getAllRequests() {

        return ResponseEntity.ok(
                victimRequestService.getAllRequests()
        );
    }

    // GET PENDING REQUESTS
    @GetMapping("/pending")
    public ResponseEntity<List<VictimRequestResponseDTO>> getPendingRequests() {

        return ResponseEntity.ok(
                victimRequestService.getPendingRequests()
        );
    }

    // GET REQUESTS BY DISASTER
    @GetMapping("/disaster/{disasterId}")
    public ResponseEntity<List<VictimRequestResponseDTO>> getRequestsByDisaster(
            @PathVariable String disasterId) {

        return ResponseEntity.ok(
                victimRequestService.getRequestsByDisaster(disasterId)
        );
    }

    // GET REQUESTS BY TEAM
    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<VictimRequestResponseDTO>> getRequestsByTeam(
            @PathVariable String teamId) {

        return ResponseEntity.ok(
                victimRequestService.getRequestsByTeam(teamId)
        );
    }

    // PRIORITY QUEUE (DISPATCH CENTER VIEW)
    @GetMapping("/priority")
    public ResponseEntity<List<VictimRequestResponseDTO>> getPriorityQueue() {

        return ResponseEntity.ok(
                victimRequestService.getPriorityQueue()
        );
    }

    // DELETE REQUEST
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRequest(@PathVariable String id) {

        victimRequestService.deleteRequest(id);

        return ResponseEntity.ok("Victim request deleted successfully");
    }

}