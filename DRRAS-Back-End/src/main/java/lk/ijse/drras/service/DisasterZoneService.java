package lk.ijse.drras.service;

import lk.ijse.drras.dto.DisasterZoneDTO;

import java.util.List;
import java.util.UUID;

public interface DisasterZoneService {

    DisasterZoneDTO createDisasterZone(DisasterZoneDTO dto);

    DisasterZoneDTO updateDisasterZone(UUID id, DisasterZoneDTO dto);

    DisasterZoneDTO getDisasterZoneById(UUID id);

    List<DisasterZoneDTO> getAllDisasterZones();

    List<DisasterZoneDTO> getActiveDisasterZones();

    void deleteDisasterZone(UUID id);
}