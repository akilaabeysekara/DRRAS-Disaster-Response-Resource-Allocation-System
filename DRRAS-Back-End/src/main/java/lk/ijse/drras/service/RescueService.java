package lk.ijse.drras.service;

import lk.ijse.drras.dto.rescue.rescuemission.RescueMissionCreateDTO;
import lk.ijse.drras.dto.rescue.rescuemission.RescueMissionResponseDTO;

import java.util.List;

public interface RescueService {

    RescueMissionResponseDTO createMission(RescueMissionCreateDTO dto);

    RescueMissionResponseDTO getMission(String id);

    List<RescueMissionResponseDTO> getAllMissions();

    void updateMissionStatus(String id);
}