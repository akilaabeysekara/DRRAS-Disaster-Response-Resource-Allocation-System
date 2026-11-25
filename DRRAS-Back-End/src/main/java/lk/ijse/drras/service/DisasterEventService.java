package lk.ijse.drras.service;

import lk.ijse.drras.dto.DisasterEventDTO;

import java.util.List;
import java.util.UUID;

public interface DisasterEventService {

    DisasterEventDTO createDisasterEvent(DisasterEventDTO dto);

    DisasterEventDTO updateDisasterEvent(UUID id, DisasterEventDTO dto);

    DisasterEventDTO getDisasterEventById(UUID id);

    List<DisasterEventDTO> getAllDisasterEvents();

    List<DisasterEventDTO> getActiveDisasterEvents();

    void deleteDisasterEvent(UUID id);
}