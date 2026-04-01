package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.rescueteammember.*;

import java.util.List;

public interface RescueTeamMemberService {

    //Create new team member
    RescueTeamMemberResponseDTO createMember(RescueTeamMemberCreateDTO dto);

    //Update existing member
    RescueTeamMemberResponseDTO updateMember(String id, RescueTeamMemberUpdateDTO dto);

    //Get member by id
    RescueTeamMemberResponseDTO getMemberById(String id);

    //Get all members
    List<RescueTeamMemberResponseDTO> getAllMembers();

    //Get members of a rescue team
    List<RescueTeamMemberResponseDTO> getMembersByTeam(String teamId);

    //Delete member
    void deleteMember(String id);
}