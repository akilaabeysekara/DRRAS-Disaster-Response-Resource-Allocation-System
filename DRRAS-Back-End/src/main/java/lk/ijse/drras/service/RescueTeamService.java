package lk.ijse.drras.service;

import lk.ijse.drras.dto.RescueTeamDTO;

import java.util.List;

public interface RescueTeamService {

    void saveRescueTeam(RescueTeamDTO dto);

    void updateRescueTeam(String id, RescueTeamDTO dto);

    void deleteRescueTeam(String id);

    RescueTeamDTO getSelectedRescueTeam(String id);

    List<RescueTeamDTO> getAllRescueTeams();
}