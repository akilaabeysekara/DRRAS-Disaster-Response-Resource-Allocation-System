package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.rescueupdate.RescueUpdateCreateDTO;
import lk.ijse.drras.dto.rescue.rescueupdate.RescueUpdateResponseDTO;

import java.util.List;

public interface RescueUpdateService {

    //Create new rescue update
    RescueUpdateResponseDTO createRescueUpdate(RescueUpdateCreateDTO dto);

    //Get update by id
    RescueUpdateResponseDTO getRescueUpdateById(String id);

    //Get all updates
    List<RescueUpdateResponseDTO> getAllRescueUpdates();

    //Get updates by mission
    List<RescueUpdateResponseDTO> getUpdatesByMission(String missionId);

}