package lk.ijse.drras.service;

import lk.ijse.drras.dto.DisasterEventDTO;

import java.util.List;

public interface DisasterEventService {

    DisasterEventDTO createDisasterEvent(DisasterEventDTO dto);

    DisasterEventDTO updateDisasterEvent(String id, DisasterEventDTO dto);

    DisasterEventDTO getDisasterEventById(String id);

    List<DisasterEventDTO> getAllDisasterEvents();

    List<DisasterEventDTO> getActiveDisasterEvents();

    void deleteDisasterEvent(String id);
}