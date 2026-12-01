package lk.ijse.drras.service;

import lk.ijse.drras.dto.DisasterZoneDTO;
import lk.ijse.drras.dto.RiskOverrideDTO;
import lk.ijse.drras.dto.ZoneRiskEventDTO;

import java.util.List;
import java.util.UUID;

public interface DisasterZoneService {

    DisasterZoneDTO createDisasterZone(DisasterZoneDTO dto);

    DisasterZoneDTO updateDisasterZone(UUID id, DisasterZoneDTO dto);

    DisasterZoneDTO getDisasterZoneById(UUID id);

    List<DisasterZoneDTO> getAllDisasterZones();

    List<DisasterZoneDTO> getActiveDisasterZones();

    List<DisasterZoneDTO> getHighRiskZones();

    void deleteDisasterZone(UUID id);

    ZoneRiskEventDTO overrideRisk(UUID id, RiskOverrideDTO dto);

    ZoneRiskEventDTO recalculateRisk(UUID id);

    List<ZoneRiskEventDTO> getRiskHistory(UUID id);
}
