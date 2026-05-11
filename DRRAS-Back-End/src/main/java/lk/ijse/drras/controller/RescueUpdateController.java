package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.RescueUpdateDTO;
import lk.ijse.drras.service.RescueUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rescue-updates")
@RequiredArgsConstructor
@CrossOrigin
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
            @PathVariable String id,
            @Valid @RequestBody RescueUpdateDTO dto
    ) {

        rescueUpdateService.updateRescueUpdate(id, dto);

        return ResponseEntity.ok(
                "Rescue Update Updated Successfully"
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRescueUpdate(
            @PathVariable String id
    ) {

        rescueUpdateService.deleteRescueUpdate(id);

        return ResponseEntity.ok(
                "Rescue Update Deleted Successfully"
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSelectedRescueUpdate(
            @PathVariable String id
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