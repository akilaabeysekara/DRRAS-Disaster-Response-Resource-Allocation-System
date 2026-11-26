package lk.ijse.drras.service;

import lk.ijse.drras.dto.RescueUpdateDTO;

import java.util.List;
import java.util.UUID;

public interface RescueUpdateService {

    void saveRescueUpdate(RescueUpdateDTO dto);

    void updateRescueUpdate(UUID id, RescueUpdateDTO dto);

    void deleteRescueUpdate(UUID id);

    RescueUpdateDTO getSelectedRescueUpdate(UUID id);

    List<RescueUpdateDTO> getAllRescueUpdates();

    List<RescueUpdateDTO> getUpdatesForMission(UUID missionId);
}