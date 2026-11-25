package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.RescueUpdateDTO;
import lk.ijse.drras.service.RescueUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rescue-updates")
@RequiredArgsConstructor
public class RescueUpdateController {

    private final RescueUpdateService rescueUpdateService;

    @PostMapping
    public ResponseEntity<?> saveRescueUpdate(
            @Valid @RequestBody RescueUpdateDTO dto
    ) {

        rescueUpdateService.saveRescueUpdate(dto);

        return new ResponseEntity<>(
                "Rescue Update Saved Successfully",
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRescueUpdate(
            @PathVariable UUID id,
            @Valid @RequestBody RescueUpdateDTO dto
    ) {

        rescueUpdateService.updateRescueUpdate(id, dto);

        return ResponseEntity.ok(
                "Rescue Update Updated Successfully"
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRescueUpdate(
            @PathVariable UUID id
    ) {

        rescueUpdateService.deleteRescueUpdate(id);

        return ResponseEntity.ok(
                "Rescue Update Deleted Successfully"
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSelectedRescueUpdate(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                rescueUpdateService.getSelectedRescueUpdate(id)
        );
    }

    @GetMapping
    public ResponseEntity<?> getAllRescueUpdates() {

        return ResponseEntity.ok(
                rescueUpdateService.getAllRescueUpdates()
        );
    }
}