package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimCreateDTO;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimResponseDTO;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimUpdateDTO;

import java.util.List;

public interface MissionVictimService {

    //Create mission victim
    MissionVictimResponseDTO create(MissionVictimCreateDTO dto);

    //Update mission victim
    MissionVictimResponseDTO update(String id, MissionVictimUpdateDTO dto);

    //Get one mission victim
    MissionVictimResponseDTO getById(String id);

    //Get all mission victims
    List<MissionVictimResponseDTO> getAll();

    //Delete mission victim
    void delete(String id);
}