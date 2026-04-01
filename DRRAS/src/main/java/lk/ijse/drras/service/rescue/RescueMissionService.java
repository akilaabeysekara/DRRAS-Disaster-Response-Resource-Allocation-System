package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.rescuemission.*;

import java.util.List;

public interface RescueMissionService {

    //Create mission
    RescueMissionResponseDTO createMission(RescueMissionCreateDTO dto);

    //Get mission by id
    RescueMissionResponseDTO getMission(String id);

    //Get all missions
    List<RescueMissionResponseDTO> getAllMissions();

    //Update mission
    RescueMissionResponseDTO updateMission(String id, RescueMissionUpdateDTO dto);

    //Delete mission
    void deleteMission(String id);

}