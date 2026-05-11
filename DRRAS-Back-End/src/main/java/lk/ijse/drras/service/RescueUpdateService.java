package lk.ijse.drras.service;

import lk.ijse.drras.dto.RescueUpdateDTO;

import java.util.List;

public interface RescueUpdateService {

    void saveRescueUpdate(RescueUpdateDTO dto);

    void updateRescueUpdate(String id, RescueUpdateDTO dto);

    void deleteRescueUpdate(String id);

    RescueUpdateDTO getSelectedRescueUpdate(String id);

    List<RescueUpdateDTO> getAllRescueUpdates();
}