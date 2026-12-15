package lk.ijse.drras.service.disaster.impl;
import lk.ijse.drras.service.disaster.DisasterEventService;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.geo.LocationPins;


import lk.ijse.drras.dto.disaster.DisasterEventDTO;
import lk.ijse.drras.dto.disaster.DisasterEventHistoryDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterEventHistory;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.disaster.DisasterEventType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.AlertRepository;
import lk.ijse.drras.repository.disaster.DamageReportRepository;
import lk.ijse.drras.repository.disaster.DisasterEventHistoryRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.util.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DisasterEventServiceImpl implements DisasterEventService {

    private static final List<DisasterStatus> ACTIVE_STATUSES = List.of(
            DisasterStatus.ACTIVE,
            DisasterStatus.CONTAINED
    );

    private final DisasterEventRepository disasterEventRepository;
    private final DisasterEventHistoryRepository disasterEventHistoryRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final DisasterZoneRepository disasterZoneRepository;
    private final AlertRepository alertRepository;
    private final DamageReportRepository damageReportRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final ActingUser actingUser;
    private final LocationPins locationPins;

    @Override
    @Transactional
    public DisasterEventDTO createDisasterEvent(DisasterEventDTO dto) {
        User actor = actingUser.require();
        GeoLocation location = geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

        DisasterStatus status = resolveCreateStatus(dto);
        DisasterEvent event = new DisasterEvent();
        event.setDisasterType(dto.getDisasterType());
        event.setDescription(requireText(dto.getDescription(), "Description is required"));
        event.setStartTime(dto.getStartTime());
        event.setLocation(location);
        event.setSeverity(dto.getSeverity());
        event.setStatus(status);
        event.setEndTime(status.isActive() ? null : closingTime(status));

        DisasterEvent saved = disasterEventRepository.save(event);
        record(saved, DisasterEventType.REGISTERED, "Disaster registered.", actor);
        return toDto(saved);
    }

    @Override
    @Transactional
    public DisasterEventDTO updateDisasterEvent(UUID id, DisasterEventDTO dto) {
        User actor = actingUser.require();
        DisasterEvent event = disasterEventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));

        DisasterStatus current = event.getStatus();
        DisasterStatus target = resolveUpdateStatus(current, dto);
        boolean statusChanged = target != current;
        if (statusChanged) {
            if (!current.canTransitionTo(target)) {
                throw new CustomException(
                        "Invalid disaster status transition from " + current + " to " + target
                );
            }
            event.setStatus(target);
            if (target.isActive()) {
                event.setEndTime(null);
            } else if (target == DisasterStatus.RESOLVED || target == DisasterStatus.DISMISSED) {
                event.setEndTime(LocalDateTime.now());
            }
        }

        boolean detailsChanged = false;
        if (dto.getDisasterType() != null && dto.getDisasterType() != event.getDisasterType()) {
            event.setDisasterType(dto.getDisasterType());
            detailsChanged = true;
        }
        if (dto.getDescription() != null) {
            String description = requireText(dto.getDescription(), "Description is required");
            if (!description.equals(event.getDescription())) {
                event.setDescription(description);
                detailsChanged = true;
            }
        }
        if (dto.getStartTime() != null && !dto.getStartTime().equals(event.getStartTime())) {
            event.setStartTime(dto.getStartTime());
            detailsChanged = true;
        }
        if (dto.getSeverity() != null && dto.getSeverity() != event.getSeverity()) {
            event.setSeverity(dto.getSeverity());
            detailsChanged = true;
        }
        boolean inline = LocationPins.hasInlinePin(
                dto.getLatitude(), dto.getLongitude(), dto.getAddress(), dto.getDistrict(), dto.getProvince());
        boolean differentLocation = dto.getLocationId() != null
                && !dto.getLocationId().equals(event.getLocation().getId().toString());
        if (inline && differentLocation) {
            throw new CustomException("Send either an existing location or inline coordinates");
        }
        if (inline) {
            event.setLocation(locationPins.fork(
                    dto.getLatitude(), dto.getLongitude(), dto.getAddress(), dto.getDistrict(), dto.getProvince()));
            detailsChanged = true;
        } else if (differentLocation) {
            GeoLocation location = geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
            event.setLocation(location);
            detailsChanged = true;
        }

        if (statusChanged || detailsChanged) {
            disasterEventRepository.save(event);
        }
        if (statusChanged) {
            record(event, eventTypeFor(current, target), messageFor(current, target), actor);
        }
        if (detailsChanged) {
            record(event, DisasterEventType.UPDATED, "Disaster details updated.", actor);
        }
        return toDto(event);
    }

    @Override
    @Transactional(readOnly = true)
    public DisasterEventDTO getDisasterEventById(UUID id) {
        return toDto(disasterEventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisasterEventDTO> getAllDisasterEvents() {
        return disasterEventRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DisasterEventDTO> pageDisasterEvents(Pageable pageable) {
        return PageResponse.of(disasterEventRepository.findAll(pageable), this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisasterEventDTO> getActiveDisasterEvents() {
        return disasterEventRepository.findByStatusInOrderByStartTimeDescIdAsc(ACTIVE_STATUSES)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DisasterEventDTO> pageActiveDisasterEvents(Pageable pageable) {
        return PageResponse.of(disasterEventRepository.findByStatusIn(ACTIVE_STATUSES, pageable), this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisasterEventHistoryDTO> getEvents(UUID id) {
        if (!disasterEventRepository.existsById(id)) {
            throw new ResourceNotFoundException("Disaster event not found");
        }
        return disasterEventHistoryRepository.findByDisasterEvent_IdOrderByCreatedAtAscIdAsc(id)
                .stream()
                .map(this::toHistoryDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteDisasterEvent(UUID id) {
        DisasterEvent event = disasterEventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
        if (disasterEventHistoryRepository.existsByDisasterEvent_Id(id)) {
            throw new CustomException("Disaster history cannot be deleted");
        }
        if (disasterZoneRepository.existsByDisasterEvent_Id(id)
                || alertRepository.existsByDisasterEvent_Id(id)
                || damageReportRepository.existsByDisasterEvent_Id(id)
                || victimRequestRepository.existsByDisasterEvent_Id(id)) {
            throw new CustomException("Disaster event cannot be deleted while related records exist");
        }
        disasterEventRepository.delete(event);
    }

    private DisasterStatus resolveCreateStatus(DisasterEventDTO dto) {
        if (dto.getStatus() != null && dto.getActive() != null && dto.getActive() != dto.getStatus().isActive()) {
            throw new CustomException("Active flag conflicts with disaster status");
        }
        if (dto.getStatus() != null) {
            return dto.getStatus();
        }
        if (dto.getActive() == null || dto.getActive()) {
            return DisasterStatus.ACTIVE;
        }
        return DisasterStatus.RESOLVED;
    }

    private DisasterStatus resolveUpdateStatus(DisasterStatus current, DisasterEventDTO dto) {
        if (dto.getStatus() != null && dto.getActive() != null && dto.getActive() != dto.getStatus().isActive()) {
            throw new CustomException("Active flag conflicts with disaster status");
        }
        if (dto.getStatus() != null) {
            return dto.getStatus();
        }
        if (dto.getActive() == null) {
            return current;
        }
        return switch (current) {
            case ACTIVE, CONTAINED -> dto.getActive() ? current : DisasterStatus.RESOLVED;
            case UNVERIFIED -> dto.getActive() ? DisasterStatus.ACTIVE : DisasterStatus.DISMISSED;
            case RESOLVED -> dto.getActive() ? DisasterStatus.ACTIVE : DisasterStatus.RESOLVED;
            case DISMISSED -> {
                if (dto.getActive()) {
                    throw new ConflictException("Dismissed disaster event cannot be reactivated");
                }
                yield current;
            }
        };
    }

    private static LocalDateTime closingTime(DisasterStatus status) {
        if (status == DisasterStatus.RESOLVED || status == DisasterStatus.DISMISSED) {
            return LocalDateTime.now();
        }
        return null;
    }

    private static DisasterEventType eventTypeFor(DisasterStatus from, DisasterStatus to) {
        if (to == DisasterStatus.RESOLVED) {
            return DisasterEventType.RESOLVED;
        }
        if (to == DisasterStatus.DISMISSED) {
            return DisasterEventType.DISMISSED;
        }
        if (to == DisasterStatus.CONTAINED) {
            return DisasterEventType.CONTAINED;
        }
        if (to == DisasterStatus.ACTIVE && from == DisasterStatus.RESOLVED) {
            return DisasterEventType.REOPENED;
        }
        return DisasterEventType.ACTIVATED;
    }

    private static String messageFor(DisasterStatus from, DisasterStatus to) {
        return switch (eventTypeFor(from, to)) {
            case RESOLVED -> "Disaster resolved.";
            case DISMISSED -> "Disaster dismissed.";
            case CONTAINED -> "Disaster contained.";
            case REOPENED -> "Disaster reopened.";
            case ACTIVATED -> "Disaster activated.";
            default -> "Disaster status updated.";
        };
    }

    private void record(DisasterEvent event, DisasterEventType type, String message, User actor) {
        DisasterEventHistory history = new DisasterEventHistory();
        history.setDisasterEvent(event);
        history.setEventType(type);
        history.setMessage(message);
        history.setActor(actor);
        disasterEventHistoryRepository.save(history);
    }

    private DisasterEventDTO toDto(DisasterEvent event) {
        DisasterEventDTO dto = new DisasterEventDTO();
        dto.setId(event.getId().toString());
        dto.setDisasterType(event.getDisasterType());
        dto.setDescription(event.getDescription());
        dto.setStartTime(event.getStartTime());
        dto.setEndTime(event.getEndTime());
        dto.setSeverity(event.getSeverity());
        dto.setStatus(event.getStatus());
        dto.setActive(event.getStatus() != null && event.getStatus().isActive());
        dto.setLocationId(event.getLocation().getId().toString());
        dto.setDistrict(event.getLocation().getDistrict());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        return dto;
    }

    private DisasterEventHistoryDTO toHistoryDto(DisasterEventHistory history) {
        DisasterEventHistoryDTO dto = new DisasterEventHistoryDTO();
        dto.setId(history.getId().toString());
        dto.setEventType(history.getEventType());
        dto.setMessage(history.getMessage());
        dto.setDisasterEventId(history.getDisasterEvent().getId().toString());
        dto.setCreatedAt(history.getCreatedAt());
        dto.setUpdatedAt(history.getUpdatedAt());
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
