package lk.ijse.drras.service;

import lk.ijse.drras.dto.DisasterZoneDTO;

import java.util.List;

public interface DisasterZoneService {

    DisasterZoneDTO createDisasterZone(DisasterZoneDTO dto);

    DisasterZoneDTO updateDisasterZone(String id, DisasterZoneDTO dto);

    DisasterZoneDTO getDisasterZoneById(String id);

    List<DisasterZoneDTO> getAllDisasterZones();

    List<DisasterZoneDTO> getActiveDisasterZones();

    void deleteDisasterZone(String id);
}