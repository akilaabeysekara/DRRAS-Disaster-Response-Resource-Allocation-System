package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.rescueteammember.*;
import lk.ijse.drras.service.rescue.RescueTeamMemberService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rescue-team-members")
@RequiredArgsConstructor
public class RescueTeamMemberController {

    private final RescueTeamMemberService service;

    //Create member
    @PostMapping
    public RescueTeamMemberResponseDTO createMember(
            @Valid @RequestBody RescueTeamMemberCreateDTO dto) {

        return service.createMember(dto);
    }


    //Update member
    @PutMapping("/{id}")
    public RescueTeamMemberResponseDTO updateMember(
            @PathVariable String id,
            @Valid @RequestBody RescueTeamMemberUpdateDTO dto) {

        return service.updateMember(id, dto);
    }


    //Get member by ID
    @GetMapping("/{id}")
    public RescueTeamMemberResponseDTO getMember(@PathVariable String id) {

        return service.getMemberById(id);
    }


    //Get all members
    @GetMapping
    public List<RescueTeamMemberResponseDTO> getAllMembers() {

        return service.getAllMembers();
    }


    //Get members by team
    @GetMapping("/team/{teamId}")
    public List<RescueTeamMemberResponseDTO> getMembersByTeam(@PathVariable String teamId) {

        return service.getMembersByTeam(teamId);
    }


    //Delete member
    @DeleteMapping("/{id}")
    public void deleteMember(@PathVariable String id) {

        service.deleteMember(id);
    }
}