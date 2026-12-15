package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.DisasterZoneDTO;
import lk.ijse.drras.dto.disaster.RiskOverrideDTO;
import lk.ijse.drras.dto.disaster.ZoneRiskEventDTO;

import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface DisasterZoneService {

    DisasterZoneDTO createDisasterZone(DisasterZoneDTO dto);

    DisasterZoneDTO updateDisasterZone(UUID id, DisasterZoneDTO dto);

    DisasterZoneDTO getDisasterZoneById(UUID id);

    List<DisasterZoneDTO> getAllDisasterZones();

    PageResponse<DisasterZoneDTO> pageDisasterZones(Pageable pageable);

    List<DisasterZoneDTO> getActiveDisasterZones();

    PageResponse<DisasterZoneDTO> pageActiveDisasterZones(Pageable pageable);

    List<DisasterZoneDTO> getHighRiskZones();

    void deleteDisasterZone(UUID id);

    ZoneRiskEventDTO overrideRisk(UUID id, RiskOverrideDTO dto);

    ZoneRiskEventDTO recalculateRisk(UUID id);

    List<ZoneRiskEventDTO> getRiskHistory(UUID id);
}
