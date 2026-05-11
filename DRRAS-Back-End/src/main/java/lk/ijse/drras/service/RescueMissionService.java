package lk.ijse.drras.service;

import lk.ijse.drras.dto.RescueMissionDTO;

import java.util.List;

public interface RescueMissionService {

    void saveRescueMission(RescueMissionDTO dto);

    void updateRescueMission(String id, RescueMissionDTO dto);

    void deleteRescueMission(String id);

    RescueMissionDTO getSelectedRescueMission(String id);

    List<RescueMissionDTO> getAllRescueMissions();
}