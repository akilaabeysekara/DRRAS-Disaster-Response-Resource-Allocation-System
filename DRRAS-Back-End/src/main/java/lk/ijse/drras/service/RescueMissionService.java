package lk.ijse.drras.service;

import lk.ijse.drras.dto.RescueMissionDTO;

import java.util.List;
import java.util.UUID;

public interface RescueMissionService {

    void saveRescueMission(RescueMissionDTO dto);

    void updateRescueMission(UUID id, RescueMissionDTO dto);

    void deleteRescueMission(UUID id);

    RescueMissionDTO getSelectedRescueMission(UUID id);

    List<RescueMissionDTO> getAllRescueMissions();
}