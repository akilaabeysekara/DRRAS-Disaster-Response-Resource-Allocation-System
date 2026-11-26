package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DisasterZoneDTO;
import lk.ijse.drras.dto.ZoneRisk;
import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.DisasterZone;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.enums.DisasterStatus;
import lk.ijse.drras.enums.RiskLevel;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.DisasterZoneRepository;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.service.DisasterZoneService;
import lk.ijse.drras.service.SeverityScoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DisasterZoneServiceImpl implements DisasterZoneService {

    private static final List<DisasterStatus> ACTIVE_STATUSES = List.of(
            DisasterStatus.ACTIVE,
            DisasterStatus.CONTAINED
    );

    private final DisasterZoneRepository disasterZoneRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final SeverityScoringService severityScoringService;

    @Override
    @Transactional
    public DisasterZoneDTO createDisasterZone(DisasterZoneDTO dto) {
        DisasterEvent event = disasterEventRepository.findById(parseId(dto.getDisasterEventId(), "Disaster event is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
        GeoLocation location = geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

        DisasterZone zone = new DisasterZone();
        zone.setZoneName(requireText(dto.getZoneName(), "Zone name is required"));
        zone.setAffectedPopulation(dto.getAffectedPopulation());
        zone.setVulnerabilityLevel(dto.getVulnerabilityLevel());
        zone.setDisasterEvent(event);
        zone.setLocation(location);
        return toDto(disasterZoneRepository.save(zone));
    }

    @Override
    @Transactional
    public DisasterZoneDTO updateDisasterZone(UUID id, DisasterZoneDTO dto) {
        DisasterZone zone = disasterZoneRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disaster zone not found"));

        if (dto.getZoneName() != null) {
            zone.setZoneName(requireText(dto.getZoneName(), "Zone name is required"));
        }
        if (dto.getAffectedPopulation() != null) {
            if (dto.getAffectedPopulation() < 0) {
                throw new CustomException("Affected population cannot be negative");
            }
            zone.setAffectedPopulation(dto.getAffectedPopulation());
        }
        if (dto.getVulnerabilityLevel() != null) {
            zone.setVulnerabilityLevel(dto.getVulnerabilityLevel());
        }
        if (dto.getDisasterEventId() != null
                && !dto.getDisasterEventId().equals(zone.getDisasterEvent().getId().toString())) {
            DisasterEvent event = disasterEventRepository.findById(parseId(dto.getDisasterEventId(), "Disaster event is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
            zone.setDisasterEvent(event);
        }
        if (dto.getLocationId() != null && !dto.getLocationId().equals(zone.getLocation().getId().toString())) {
            GeoLocation location = geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
            zone.setLocation(location);
        }
        return toDto(disasterZoneRepository.save(zone));
    }

    @Override
    @Transactional(readOnly = true)
    public DisasterZoneDTO getDisasterZoneById(UUID id) {
        return toDto(disasterZoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disaster zone not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisasterZoneDTO> getAllDisasterZones() {
        return disasterZoneRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisasterZoneDTO> getActiveDisasterZones() {
        return disasterZoneRepository.findByDisasterEvent_StatusIn(ACTIVE_STATUSES)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisasterZoneDTO> getHighRiskZones() {
        return getActiveDisasterZones().stream()
                .filter(zone -> zone.getRiskLevel() != null && zone.getRiskLevel() != RiskLevel.UNASSESSED)
                .sorted(Comparator.comparing(DisasterZoneDTO::getRiskScore, Comparator.reverseOrder())
                        .thenComparing(DisasterZoneDTO::getZoneName, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(DisasterZoneDTO::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    @Transactional
    public void deleteDisasterZone(UUID id) {
        DisasterZone zone = disasterZoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disaster zone not found"));
        disasterZoneRepository.delete(zone);
    }

    private DisasterZoneDTO toDto(DisasterZone zone) {
        ZoneRisk risk = severityScoringService.assessZone(
                zone.getDisasterEvent().getSeverity(),
                zone.getDisasterEvent().getDisasterType(),
                zone.getAffectedPopulation(),
                zone.getVulnerabilityLevel()
        );
        DisasterZoneDTO dto = new DisasterZoneDTO();
        dto.setId(zone.getId().toString());
        dto.setZoneName(zone.getZoneName());
        dto.setAffectedPopulation(zone.getAffectedPopulation());
        dto.setVulnerabilityLevel(zone.getVulnerabilityLevel());
        dto.setRiskScore(risk.score());
        dto.setRiskLevel(risk.level());
        dto.setDisasterEventId(zone.getDisasterEvent().getId().toString());
        dto.setLocationId(zone.getLocation().getId().toString());
        dto.setCreatedAt(zone.getCreatedAt());
        dto.setUpdatedAt(zone.getUpdatedAt());
        return dto;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message);
        }
        return value;
    }

    private static UUID parseId(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message);
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new CustomException(message);
        }
    }
}
