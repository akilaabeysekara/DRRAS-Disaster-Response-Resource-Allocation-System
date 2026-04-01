package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.rescueupdate.RescueUpdateCreateDTO;
import lk.ijse.drras.dto.rescue.rescueupdate.RescueUpdateResponseDTO;
import lk.ijse.drras.service.rescue.RescueUpdateService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rescue-updates")
@RequiredArgsConstructor
public class RescueUpdateController {

    private final RescueUpdateService rescueUpdateService;

    //Create rescue update
    @PostMapping
    public RescueUpdateResponseDTO createUpdate(
            @Valid @RequestBody RescueUpdateCreateDTO dto
    ) {
        return rescueUpdateService.createRescueUpdate(dto);
    }

    //Get update by id
    @GetMapping("/{id}")
    public RescueUpdateResponseDTO getUpdateById(@PathVariable String id) {
        return rescueUpdateService.getRescueUpdateById(id);
    }

    //Get all updates
    @GetMapping
    public List<RescueUpdateResponseDTO> getAllUpdates() {
        return rescueUpdateService.getAllRescueUpdates();
    }

    //Get updates by mission
    @GetMapping("/mission/{missionId}")
    public List<RescueUpdateResponseDTO> getUpdatesByMission(
            @PathVariable String missionId
    ) {
        return rescueUpdateService.getUpdatesByMission(missionId);
    }
}