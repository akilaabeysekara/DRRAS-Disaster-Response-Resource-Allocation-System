package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.RescueTeamDTO;

import java.util.List;
import java.util.UUID;

public interface RescueTeamService {

    void saveRescueTeam(RescueTeamDTO dto);

    void updateRescueTeam(UUID id, RescueTeamDTO dto);

    void deleteRescueTeam(UUID id);

    RescueTeamDTO getSelectedRescueTeam(UUID id);

    List<RescueTeamDTO> getAllRescueTeams();

    List<RescueTeamDTO> getAvailableTeamsForRequest(UUID victimRequestId);
}