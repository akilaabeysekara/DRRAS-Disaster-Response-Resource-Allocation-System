package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.rescueteam.*;

import java.util.List;

public interface RescueTeamService {

    //Create rescue team
    RescueTeamResponseDTO createRescueTeam(RescueTeamCreateDTO dto);

    //Update rescue team
    RescueTeamResponseDTO updateRescueTeam(String id, RescueTeamUpdateDTO dto);

    //Get team by id
    RescueTeamResponseDTO getRescueTeam(String id);

    //Get all teams
    List<RescueTeamResponseDTO> getAllRescueTeams();

    //Delete team
    void deleteRescueTeam(String id);

    //Internal use method
    RescueTeamInternalDTO getInternalTeam(String id);

}