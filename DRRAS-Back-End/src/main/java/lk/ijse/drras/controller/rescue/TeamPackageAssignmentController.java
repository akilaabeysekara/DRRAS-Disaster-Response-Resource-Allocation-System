package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.rescue.TeamPackageAssignmentDTO;
import lk.ijse.drras.service.rescue.TeamPackageAssignmentService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/team-package-assignments")
@RequiredArgsConstructor
public class TeamPackageAssignmentController {

    private final TeamPackageAssignmentService teamPackageAssignmentService;

    @PostMapping
    public ResponseEntity<APIResponse<TeamPackageAssignmentDTO>> assign(@Valid @RequestBody TeamPackageAssignmentDTO dto) {
        TeamPackageAssignmentDTO created = teamPackageAssignmentService.assign(dto);
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Aid package assigned to the response team",
                created
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<TeamPackageAssignmentDTO>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody TeamPackageAssignmentDTO dto) {
        TeamPackageAssignmentDTO updated = teamPackageAssignmentService.updateStatus(id, dto);
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Team package assignment updated",
                updated
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<TeamPackageAssignmentDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Team package assignment retrieved",
                teamPackageAssignmentService.getById(id)
        ));
    }

    @GetMapping
    public ResponseEntity<APIResponse<List<TeamPackageAssignmentDTO>>> getAll() {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Team package assignments retrieved",
                teamPackageAssignmentService.getAll()
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> delete(@PathVariable UUID id) {
        teamPackageAssignmentService.delete(id);
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Team package assignment removed",
                null
        ));
    }
}
