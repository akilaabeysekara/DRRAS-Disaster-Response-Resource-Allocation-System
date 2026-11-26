package lk.ijse.drras.service;

import lk.ijse.drras.dto.DisasterEventDTO;
import lk.ijse.drras.dto.DisasterEventHistoryDTO;

import java.util.List;
import java.util.UUID;

public interface DisasterEventService {

    DisasterEventDTO createDisasterEvent(DisasterEventDTO dto);

    DisasterEventDTO updateDisasterEvent(UUID id, DisasterEventDTO dto);

    DisasterEventDTO getDisasterEventById(UUID id);

    List<DisasterEventDTO> getAllDisasterEvents();

    List<DisasterEventDTO> getActiveDisasterEvents();

    List<DisasterEventHistoryDTO> getEvents(UUID id);

    void deleteDisasterEvent(UUID id);
}
