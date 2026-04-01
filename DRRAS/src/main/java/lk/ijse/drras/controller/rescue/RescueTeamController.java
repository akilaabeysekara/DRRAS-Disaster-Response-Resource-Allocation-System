package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.rescueteam.*;
import lk.ijse.drras.service.rescue.RescueTeamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rescue-teams")
@RequiredArgsConstructor
public class RescueTeamController {

    private final RescueTeamService rescueTeamService;


    //Create rescue team
    @PostMapping
    public RescueTeamResponseDTO createTeam(
            @Valid @RequestBody RescueTeamCreateDTO dto
    ) {
        return rescueTeamService.createRescueTeam(dto);
    }


    //Update rescue team
    @PutMapping("/{id}")
    public RescueTeamResponseDTO updateTeam(
            @PathVariable String id,
            @Valid @RequestBody RescueTeamUpdateDTO dto
    ) {
        return rescueTeamService.updateRescueTeam(id, dto);
    }


    //Get team by id
    @GetMapping("/{id}")
    public RescueTeamResponseDTO getTeam(
            @PathVariable String id
    ) {
        return rescueTeamService.getRescueTeam(id);
    }


    //Get all teams
    @GetMapping
    public List<RescueTeamResponseDTO> getAllTeams() {
        return rescueTeamService.getAllRescueTeams();
    }


    //Delete team
    @DeleteMapping("/{id}")
    public void deleteTeam(
            @PathVariable String id
    ) {
        rescueTeamService.deleteRescueTeam(id);
    }

}