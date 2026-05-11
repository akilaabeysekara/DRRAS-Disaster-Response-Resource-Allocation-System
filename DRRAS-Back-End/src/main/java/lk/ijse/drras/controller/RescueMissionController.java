package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.RescueMissionDTO;
import lk.ijse.drras.service.RescueMissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rescue-missions")
@RequiredArgsConstructor
@CrossOrigin
public class RescueMissionController {

    private final RescueMissionService rescueMissionService;

    @PostMapping
    public ResponseEntity<?> saveRescueMission(@Valid @RequestBody RescueMissionDTO dto) {

        rescueMissionService.saveRescueMission(dto);

        return new ResponseEntity<>("Rescue Mission Saved Successfully", HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRescueMission(@PathVariable String id,
                                                 @Valid @RequestBody RescueMissionDTO dto) {

        rescueMissionService.updateRescueMission(id, dto);

        return ResponseEntity.ok("Rescue Mission Updated Successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRescueMission(@PathVariable String id) {

        rescueMissionService.deleteRescueMission(id);

        return ResponseEntity.ok("Rescue Mission Deleted Successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSelectedRescueMission(@PathVariable String id) {

        return ResponseEntity.ok(
                rescueMissionService.getSelectedRescueMission(id)
        );
    }

    @GetMapping
    public ResponseEntity<?> getAllRescueMissions() {

        return ResponseEntity.ok(
                rescueMissionService.getAllRescueMissions()
        );
    }
}