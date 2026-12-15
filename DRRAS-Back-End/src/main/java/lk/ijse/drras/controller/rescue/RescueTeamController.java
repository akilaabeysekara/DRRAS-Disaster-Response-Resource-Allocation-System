package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.rescue.RescueTeamDTO;
import lk.ijse.drras.service.rescue.RescueTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rescue-teams")
@RequiredArgsConstructor
public class RescueTeamController {

    private final RescueTeamService rescueTeamService;

    @PostMapping
    public ResponseEntity<?> saveRescueTeam(
            @Valid @RequestBody RescueTeamDTO dto
    ) {

        rescueTeamService.saveRescueTeam(dto);

        return new ResponseEntity<>(
                "Rescue Team Saved Successfully",
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRescueTeam(
            @PathVariable UUID id,
            @Valid @RequestBody RescueTeamDTO dto
    ) {

        rescueTeamService.updateRescueTeam(id, dto);

        return ResponseEntity.ok(
                "Rescue Team Updated Successfully"
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRescueTeam(
            @PathVariable UUID id
    ) {

        rescueTeamService.deleteRescueTeam(id);

        return ResponseEntity.ok(
                "Rescue Team Deleted Successfully"
        );
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableTeams(@RequestParam UUID victimRequestId) {

        return ResponseEntity.ok(
                rescueTeamService.getAvailableTeamsForRequest(victimRequestId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSelectedRescueTeam(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                rescueTeamService.getSelectedRescueTeam(id)
        );
    }

    @GetMapping
    public ResponseEntity<?> getAllRescueTeams() {

        return ResponseEntity.ok(
                rescueTeamService.getAllRescueTeams()
        );
    }
}