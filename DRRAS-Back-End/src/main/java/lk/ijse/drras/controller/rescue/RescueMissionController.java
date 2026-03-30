package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.rescuemission.*;
import lk.ijse.drras.service.rescue.RescueMissionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rescue-missions")
@RequiredArgsConstructor
public class RescueMissionController {

    private final RescueMissionService service;

    //Create rescue mission
    @PostMapping
    public RescueMissionResponseDTO createMission(
            @Valid @RequestBody RescueMissionCreateDTO dto
    ) {
        return service.createMission(dto);
    }

    //Get mission by ID
    @GetMapping("/{id}")
    public RescueMissionResponseDTO getMission(@PathVariable String id) {
        return service.getMission(id);
    }

    //Get all missions
    @GetMapping
    public List<RescueMissionResponseDTO> getAllMissions() {
        return service.getAllMissions();
    }

    //Update mission
    @PutMapping("/{id}")
    public RescueMissionResponseDTO updateMission(
            @PathVariable String id,
            @Valid @RequestBody RescueMissionUpdateDTO dto
    ) {
        return service.updateMission(id, dto);
    }

    //Delete mission
    @DeleteMapping("/{id}")
    public void deleteMission(@PathVariable String id) {
        service.deleteMission(id);
    }

}