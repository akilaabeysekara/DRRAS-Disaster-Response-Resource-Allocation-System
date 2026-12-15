package lk.ijse.drras.service.disaster.impl;
import lk.ijse.drras.service.disaster.DisasterZoneService;
import lk.ijse.drras.service.disaster.SeverityScoringService;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.geo.LocationPins;


import lk.ijse.drras.dto.disaster.DisasterZoneDTO;
import lk.ijse.drras.dto.disaster.RiskOverrideDTO;
import lk.ijse.drras.dto.disaster.ZoneRisk;
import lk.ijse.drras.dto.disaster.ZoneRiskEventDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.disaster.ZoneRiskEvent;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.disaster.ZoneRiskSource;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.disaster.ZoneRiskEventRepository;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;
import lk.ijse.drras.service.geo.PolygonValidator;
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
    private final PolygonValidator polygonValidator;
    private final LocationPins locationPins;
    private final ZoneRiskEventRepository zoneRiskEventRepository;
    private final ActingUser actingUser;

    @Override
    @Transactional
    public DisasterZoneDTO createDisasterZone(DisasterZoneDTO dto) {
        DisasterEvent event = disasterEventRepository.findById(parseId(dto.getDisasterEventId(), "Disaster event is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
        GeoLocation location = geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

        if (LocationPins.hasInlinePin(dto.getLatitude(), dto.getLongitude(), dto.getAddress(), dto.getDistrict(), dto.getProvince())) {
            throw new CustomException("Send either an existing location or inline coordinates");
        }
        DisasterZone zone = new DisasterZone();
        zone.setZoneName(requireText(dto.getZoneName(), "Zone name is required"));
        zone.setAffectedPopulation(dto.getAffectedPopulation());
        zone.setVulnerabilityLevel(dto.getVulnerabilityLevel());
        zone.setDisasterEvent(event);
        zone.setLocation(location);
        applyBoundary(zone, dto, location);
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
        GeoLocation nextLocation = resolveUpdatedPin(zone.getLocation(), dto);
        zone.setLocation(nextLocation);
        applyBoundary(zone, dto, nextLocation);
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
    public PageResponse<DisasterZoneDTO> pageDisasterZones(Pageable pageable) {
        return PageResponse.of(disasterZoneRepository.findAll(pageable), this::toDto);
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
    public PageResponse<DisasterZoneDTO> pageActiveDisasterZones(Pageable pageable) {
        return PageResponse.of(
                disasterZoneRepository.pageByDisasterEventStatusIn(ACTIVE_STATUSES, pageable),
                this::toDto
        );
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
        if (zoneRiskEventRepository.existsByDisasterZone_Id(id)) {
            throw new ConflictException("Zone risk history cannot be deleted");
        }
        disasterZoneRepository.delete(zone);
    }

    @Override
    @Transactional
    public ZoneRiskEventDTO overrideRisk(UUID id, RiskOverrideDTO dto) {
        if (dto.getRiskLevel() == null) {
            throw new CustomException("Risk level is required");
        }
        if (dto.getRiskLevel() == RiskLevel.UNASSESSED) {
            throw new CustomException("A manual risk level cannot be unassessed");
        }
        if (dto.getReason() == null || dto.getReason().isBlank()) {
            throw new CustomException("A risk override reason is required");
        }
        String reason = dto.getReason().trim();
        if (reason.length() > 500) {
            throw new CustomException("Risk reason must not exceed 500 characters");
        }
        return appendRisk(id, dto.getRiskLevel(), ZoneRiskSource.MANUAL, reason);
    }

    @Override
    @Transactional
    public ZoneRiskEventDTO recalculateRisk(UUID id) {
        DisasterZone zone = lockedZone(id);
        ZoneRisk calculated = calculatedRisk(zone);
        return toEventDto(saveRisk(zone, calculated.level(), ZoneRiskSource.CALCULATED, null, calculated));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ZoneRiskEventDTO> getRiskHistory(UUID id) {
        if (!disasterZoneRepository.existsById(id)) {
            throw new ResourceNotFoundException("Disaster zone not found");
        }
        return zoneRiskEventRepository.findByDisasterZone_IdOrderByCreatedAtAscIdAsc(id).stream()
                .map(this::toEventDto)
                .toList();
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

    private ZoneRiskEventDTO appendRisk(UUID id, RiskLevel newLevel, ZoneRiskSource source, String reason) {
        DisasterZone zone = lockedZone(id);
        ZoneRisk calculated = calculatedRisk(zone);
        return toEventDto(saveRisk(zone, newLevel, source, reason, calculated));
    }

    private DisasterZone lockedZone(UUID id) {
        return disasterZoneRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disaster zone not found"));
    }

    private ZoneRisk calculatedRisk(DisasterZone zone) {
        return severityScoringService.assessZone(
                zone.getDisasterEvent().getSeverity(),
                zone.getDisasterEvent().getDisasterType(),
                zone.getAffectedPopulation(),
                zone.getVulnerabilityLevel()
        );
    }

    private ZoneRiskEvent saveRisk(
            DisasterZone zone,
            RiskLevel newLevel,
            ZoneRiskSource source,
            String reason,
            ZoneRisk calculated
    ) {
        User actor = actingUser.require();
        ZoneRiskEvent event = new ZoneRiskEvent();
        event.setDisasterZone(zone);
        event.setActor(actor);
        event.setPreviousLevel(effectiveLevel(zone, calculated));
        event.setNewLevel(newLevel);
        event.setCalculatedScore(calculated.score());
        event.setSource(source);
        event.setReason(reason);
        return zoneRiskEventRepository.save(event);
    }

    private RiskLevel effectiveLevel(DisasterZone zone, ZoneRisk calculated) {
        return zoneRiskEventRepository.findFirstByDisasterZone_IdOrderByCreatedAtDescIdDesc(zone.getId())
                .map(ZoneRiskEvent::getNewLevel)
                .orElse(calculated.level());
    }

    private GeoLocation resolveUpdatedPin(GeoLocation current, DisasterZoneDTO dto) {
        boolean inline = LocationPins.hasInlinePin(
                dto.getLatitude(), dto.getLongitude(), dto.getAddress(), dto.getDistrict(), dto.getProvince());
        boolean differentId = dto.getLocationId() != null && !dto.getLocationId().equals(current.getId().toString());
        if (inline && differentId) {
            throw new CustomException("Send either an existing location or inline coordinates");
        }
        if (inline) {
            return locationPins.fork(dto.getLatitude(), dto.getLongitude(), dto.getAddress(), dto.getDistrict(), dto.getProvince());
        }
        if (!differentId) {
            return current;
        }
        return geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
    }

    private void applyBoundary(DisasterZone zone, DisasterZoneDTO dto, GeoLocation pin) {
        boolean clear = Boolean.TRUE.equals(dto.getClearBoundary());
        boolean supplied = dto.getBoundaryGeoJson() != null && !dto.getBoundaryGeoJson().isBlank();
        if (clear && supplied) {
            throw new CustomException("Send either a boundary or a request to clear it");
        }
        if (clear) {
            zone.setBoundaryGeoJson(null);
            return;
        }
        if (supplied) {
            String normalized = polygonValidator.normalize(dto.getBoundaryGeoJson());
            requireInside(normalized, pin);
            zone.setBoundaryGeoJson(normalized);
            return;
        }
        if (zone.getBoundaryGeoJson() != null) {
            requireInside(zone.getBoundaryGeoJson(), pin);
        }
    }

    private void requireInside(String boundary, GeoLocation pin) {
        if (!polygonValidator.contains(boundary, pin.getLongitude(), pin.getLatitude())) {
            throw new CustomException("Zone label must lie inside the boundary");
        }
    }

    private ZoneRiskEventDTO toEventDto(ZoneRiskEvent event) {
        ZoneRiskEventDTO dto = new ZoneRiskEventDTO();
        dto.setId(event.getId());
        dto.setPreviousLevel(event.getPreviousLevel());
        dto.setNewLevel(event.getNewLevel());
        dto.setCalculatedScore(event.getCalculatedScore());
        dto.setOverrideScore(event.getOverrideScore());
        dto.setSource(event.getSource());
        dto.setReason(event.getReason());
        dto.setActorId(event.getActor() == null ? null : event.getActor().getId());
        dto.setCreatedAt(event.getCreatedAt());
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
