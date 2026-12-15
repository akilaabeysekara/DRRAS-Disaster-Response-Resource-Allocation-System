package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.rescue.RescueUpdateDTO;
import lk.ijse.drras.service.rescue.RescueUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestParam;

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
    public ResponseEntity<?> getAllRescueUpdates(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        if (!lk.ijse.drras.util.PageRequests.requested(page, size)) {
            return ResponseEntity.ok(rescueUpdateService.getAllRescueUpdates());
        }
        return ResponseEntity.ok(rescueUpdateService.pageRescueUpdates(
                lk.ijse.drras.util.PageRequests.of(page, size, sort, lk.ijse.drras.util.SortFields.RESCUE_UPDATE, lk.ijse.drras.util.SortFields.CREATED)));
    }
}