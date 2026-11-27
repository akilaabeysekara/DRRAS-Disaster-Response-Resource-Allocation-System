package lk.ijse.drras.service.impl;

import jakarta.persistence.EntityManager;
import lk.ijse.drras.dto.EmergencyRegistrationDTO;
import lk.ijse.drras.dto.VictimRequestDTO;
import lk.ijse.drras.dto.VictimRequestEventDTO;
import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.entity.User;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.entity.VictimRequestEvent;
import lk.ijse.drras.enums.LocationAccuracy;
import lk.ijse.drras.enums.PriorityLevel;
import lk.ijse.drras.enums.RequestStatus;
import lk.ijse.drras.enums.ReservationStatus;
import lk.ijse.drras.enums.VictimRequestEventType;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.repository.RescueMissionRepository;
import lk.ijse.drras.repository.ResourceReservationRepository;
import lk.ijse.drras.repository.VictimRequestEventRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.SeverityScoringService;
import lk.ijse.drras.service.VictimRequestService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VictimRequestServiceImpl implements VictimRequestService {

    private static final String STALE_REQUEST =
            "Victim request changed before the operation completed. Refresh and try again.";

    private final VictimRequestRepository victimRequestRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final SeverityScoringService severityScoringService;
    private final ModelMapper modelMapper;
    private final ResourceReservationRepository resourceReservationRepository;
    private final RescueMissionRepository rescueMissionRepository;
    private final VictimRequestEventRepository victimRequestEventRepository;
    private final ActingUser actingUser;
    private final EntityManager entityManager;

    private static final List<RequestStatus> OPEN_STATUSES = List.of(
            RequestStatus.PENDING,
            RequestStatus.ASSIGNED,
            RequestStatus.IN_PROGRESS
    );

    private static final Comparator<VictimRequest> OPEN_REQUEST_ORDER = Comparator
            .comparingInt(VictimRequestServiceImpl::urgencyRank)
            .thenComparing(VictimRequest::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(VictimRequest::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    @Override
    @Transactional
    public VictimRequestDTO createVictimRequest(VictimRequestDTO dto) {
        requireSeverityInputs(dto);

        // Lock the disaster before inserting the request. Rescue, inventory, and shelter
        // never lock a disaster, so this does not invert their request-row order.
        DisasterEvent disasterEvent = disasterEventRepository
                .findByIdForUpdate(parseId(dto.getDisasterEventId(), "Disaster event is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
        requireOpenDisaster(disasterEvent);

        LocationAccuracy accuracy = dto.getLocationAccuracy() == null
                ? LocationAccuracy.EXACT
                : dto.getLocationAccuracy();
        if (accuracy != LocationAccuracy.EXACT) {
            throw new CustomException("Public registration requires an exact location");
        }
        if (dto.getContactName() == null || dto.getContactName().isBlank()
                || dto.getContactNumber() == null || dto.getContactNumber().isBlank()) {
            throw new CustomException("Contact name and phone are required");
        }
        GeoLocation location = resolveVictimLocation(accuracy, dto.getLocationId(), disasterEvent);

        VictimRequest victimRequest = modelMapper.map(dto, VictimRequest.class);
        victimRequest.setDisasterEvent(disasterEvent);
        victimRequest.setLocation(location);
        victimRequest.setLocationAccuracy(accuracy);
        victimRequest.setContactName(dto.getContactName().trim());
        victimRequest.setContactNumber(dto.getContactNumber().trim());
        victimRequest.setStatus(RequestStatus.PENDING);
        applySeverity(victimRequest);

        VictimRequest savedRequest = victimRequestRepository.save(victimRequest);
        record(savedRequest, VictimRequestEventType.CREATED, "Victim request registered.", null);
        return convertToDTO(savedRequest);
    }

    @Override
    @Transactional
    public VictimRequestDTO registerEmergency(EmergencyRegistrationDTO dto) {
        if (dto.getEmergencyType() == null || dto.getCondition() == null || dto.getNumberOfPeople() == null) {
            throw new CustomException("Emergency type, victim condition, and number of people are required");
        }
        if (dto.getNumberOfPeople() <= 0) {
            throw new CustomException("Number of people must be positive");
        }
        if (dto.getLocationAccuracy() == null) {
            throw new CustomException("Location accuracy is required");
        }
        if (dto.getDescription() == null || dto.getDescription().isBlank()) {
            throw new CustomException("Description is required");
        }
        if (dto.getAssistanceType() == null) {
            throw new CustomException("Assistance type is required");
        }

        User actor = actingUser.require();
        DisasterEvent disasterEvent = disasterEventRepository
                .findByIdForUpdate(parseId(dto.getDisasterEventId(), "Disaster event is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
        requireOpenDisaster(disasterEvent);
        GeoLocation location = resolveVictimLocation(dto.getLocationAccuracy(), dto.getLocationId(), disasterEvent);

        VictimRequest victimRequest = new VictimRequest();
        victimRequest.setDisasterEvent(disasterEvent);
        victimRequest.setLocation(location);
        victimRequest.setLocationAccuracy(dto.getLocationAccuracy());
        victimRequest.setEmergencyType(dto.getEmergencyType());
        victimRequest.setAssistanceType(dto.getAssistanceType());
        victimRequest.setDescription(dto.getDescription().trim());
        victimRequest.setNumberOfPeople(dto.getNumberOfPeople());
        victimRequest.setCondition(dto.getCondition());
        victimRequest.setContactName(blankToNull(dto.getContactName()));
        victimRequest.setContactNumber(blankToNull(dto.getContactNumber()));
        victimRequest.setStatus(RequestStatus.PENDING);
        applySeverity(victimRequest);

        VictimRequest savedRequest = victimRequestRepository.save(victimRequest);
        record(savedRequest, VictimRequestEventType.CREATED, "Victim request registered.", actor);
        return convertToDTO(savedRequest);
    }

    @Override
    @Transactional
    public VictimRequestDTO updateVictimRequest(UUID id, VictimRequestDTO dto) {
        UUID currentDisasterId = victimRequestRepository.findDisasterIdById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Victim request not found"));
        // Flush first. clear() would drop an allocation saved earlier in the same transaction.
        entityManager.flush();
        entityManager.clear();

        UUID requestedDisasterId = dto.getDisasterEventId() == null || dto.getDisasterEventId().isBlank()
                ? null
                : parseId(dto.getDisasterEventId(), "Disaster event is required");
        boolean changingDisaster = requestedDisasterId != null && !requestedDisasterId.equals(currentDisasterId);

        User actor = actingUser.require();
        DisasterEvent destination = null;
        if (changingDisaster) {
            destination = disasterEventRepository.findByIdForUpdate(requestedDisasterId)
                    .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
            requireOpenDisaster(destination);
        }

        VictimRequest victimRequest = victimRequestRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Victim request not found"));
        if (victimRequest.getDisasterEvent() == null
                || !currentDisasterId.equals(victimRequest.getDisasterEvent().getId())) {
            throw new ConflictException(STALE_REQUEST);
        }

        if (dto.getStatus() != null && dto.getStatus() != victimRequest.getStatus()) {
            if (victimRequest.getStatus() == null || !victimRequest.getStatus().canTransitionTo(dto.getStatus())) {
                throw new CustomException(
                        "Invalid victim request status transition from "
                                + victimRequest.getStatus() + " to " + dto.getStatus()
                );
            }
            if (dto.getStatus() == RequestStatus.CANCELLED && hasActiveMission(victimRequest.getId())) {
                throw new CustomException(
                        "Victim request cannot be cancelled while a rescue mission is active"
                );
            }
            if (dto.getStatus() == RequestStatus.COMPLETED
                    && !resourceReservationRepository.existsByVictimRequest_IdAndStatus(
                            victimRequest.getId(), ReservationStatus.ALLOCATED)) {
                throw new CustomException(
                        "Victim request cannot be completed without a verified resource allocation"
                );
            }
        }

        if (dto.getNumberOfPeople() != null && dto.getNumberOfPeople() <= 0) {
            throw new CustomException("Number of people must be positive");
        }

        boolean recalculateSeverity = false;
        RequestStatus previousStatus = victimRequest.getStatus();

        if (dto.getEmergencyType() != null) {
            victimRequest.setEmergencyType(dto.getEmergencyType());
            recalculateSeverity = true;
        }
        if (dto.getAssistanceType() != null) {
            victimRequest.setAssistanceType(dto.getAssistanceType());
        }
        if (dto.getDescription() != null) {
            victimRequest.setDescription(dto.getDescription());
        }
        if (dto.getNumberOfPeople() != null) {
            victimRequest.setNumberOfPeople(dto.getNumberOfPeople());
            recalculateSeverity = true;
        }
        if (dto.getCondition() != null) {
            victimRequest.setCondition(dto.getCondition());
            recalculateSeverity = true;
        }
        if (dto.getContactName() != null) {
            victimRequest.setContactName(dto.getContactName());
        }
        if (dto.getContactNumber() != null) {
            victimRequest.setContactNumber(dto.getContactNumber());
        }
        if (changingDisaster) {
            victimRequest.setDisasterEvent(destination);
        }
        boolean locationChanged = applyLocationUpdate(victimRequest, dto, destination == null
                ? victimRequest.getDisasterEvent()
                : destination);
        if (victimRequest.getLocation() != null
                && victimRequest.getLocationAccuracy() != null
                && victimRequest.getLocationAccuracy().needsPoint()
                && victimRequest.getDisasterEvent().getLocation() != null
                && victimRequest.getDisasterEvent().getLocation().getId().equals(victimRequest.getLocation().getId())
                && (locationChanged || changingDisaster)) {
            throw new CustomException("Victim location must not reuse the disaster location");
        }
        if (recalculateSeverity) {
            applySeverity(victimRequest);
        }

        boolean statusChanged = false;
        if (dto.getStatus() != null && dto.getStatus() != previousStatus) {
            victimRequest.setStatus(dto.getStatus());
            statusChanged = true;
        }

        VictimRequest updatedRequest = victimRequestRepository.save(victimRequest);
        if (statusChanged) {
            recordStatusChange(updatedRequest, previousStatus, updatedRequest.getStatus(), actor);
        }
        if (locationChanged) {
            record(updatedRequest, VictimRequestEventType.LOCATION_CHANGED,
                    "Location updated to " + updatedRequest.getLocationAccuracy() + ".", actor);
        }
        return convertToDTO(updatedRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public VictimRequestDTO getVictimRequestById(UUID id) {
        return convertToDTO(victimRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Victim request not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VictimRequestDTO> getAllVictimRequests() {
        return victimRequestRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VictimRequestDTO> getOpenVictimRequestsByPriority() {
        return victimRequestRepository.findByStatusIn(OPEN_STATUSES)
                .stream()
                .filter(request -> request.getStatus() != null && request.getStatus().isOpen())
                .sorted(OPEN_REQUEST_ORDER)
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VictimRequestDTO> getLocatedVictimRequests() {
        return victimRequestRepository.findByLocationAccuracyInAndLocationIsNotNull(List.of(
                        LocationAccuracy.EXACT,
                        LocationAccuracy.APPROXIMATE))
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VictimRequestEventDTO> getEvents(UUID id) {
        if (!victimRequestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Victim request not found");
        }
        return victimRequestEventRepository.findByVictimRequest_IdOrderByCreatedAtAscIdAsc(id)
                .stream()
                .map(this::toEventDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteVictimRequest(UUID id) {
        VictimRequest victimRequest = victimRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Victim request not found"));
        if (victimRequestEventRepository.existsByVictimRequest_Id(id)) {
            throw new CustomException("Victim request history cannot be deleted");
        }
        victimRequestRepository.delete(victimRequest);
    }

    private void requireOpenDisaster(DisasterEvent disasterEvent) {
        if (disasterEvent.getStatus() == null || !disasterEvent.getStatus().isActive()) {
            throw new CustomException("Victim requests can only be registered for an active disaster");
        }
    }

    /**
     * Sees missions committed while this transaction waited for the request lock.
     * A plain exists() can miss them under repeatable read. The query locks mission
     * rows only, after the request lock, so it does not take the team lock.
     */
    private boolean hasActiveMission(UUID requestId) {
        return !rescueMissionRepository.lockActiveIds(requestId).isEmpty();
    }

    void recordStatusChange(VictimRequest request, RequestStatus previous, RequestStatus next, User actor) {
        record(
                request,
                VictimRequestEventType.STATUS_CHANGED,
                "Status changed from " + previous + " to " + next + ".",
                actor
        );
    }

    private void record(VictimRequest request, VictimRequestEventType type, String message, User actor) {
        VictimRequestEvent event = new VictimRequestEvent();
        event.setVictimRequest(request);
        event.setEventType(type);
        event.setMessage(message);
        event.setActor(actor);
        victimRequestEventRepository.save(event);
    }

    private VictimRequestDTO convertToDTO(VictimRequest victimRequest) {
        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setId(victimRequest.getId().toString());
        dto.setEmergencyType(victimRequest.getEmergencyType());
        dto.setAssistanceType(victimRequest.getAssistanceType());
        dto.setDescription(victimRequest.getDescription());
        dto.setNumberOfPeople(victimRequest.getNumberOfPeople());
        dto.setCondition(victimRequest.getCondition());
        dto.setContactName(victimRequest.getContactName());
        dto.setContactNumber(victimRequest.getContactNumber());
        dto.setSeverityScore(victimRequest.getSeverityScore());
        dto.setPriorityLevel(victimRequest.getPriorityLevel());
        dto.setStatus(victimRequest.getStatus());
        dto.setDisasterEventId(victimRequest.getDisasterEvent().getId().toString());
        dto.setLocationId(victimRequest.getLocation() == null ? null : victimRequest.getLocation().getId().toString());
        dto.setLocationAccuracy(victimRequest.getLocationAccuracy());
        dto.setCreatedAt(victimRequest.getCreatedAt());
        dto.setUpdatedAt(victimRequest.getUpdatedAt());
        return dto;
    }

    private VictimRequestEventDTO toEventDto(VictimRequestEvent event) {
        VictimRequestEventDTO dto = new VictimRequestEventDTO();
        dto.setId(event.getId().toString());
        dto.setEventType(event.getEventType());
        dto.setMessage(event.getMessage());
        dto.setVictimRequestId(event.getVictimRequest().getId().toString());
        dto.setActorId(event.getActor() == null ? null : event.getActor().getId());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        return dto;
    }

    private void requireSeverityInputs(VictimRequestDTO dto) {
        if (dto.getEmergencyType() == null || dto.getCondition() == null || dto.getNumberOfPeople() == null) {
            throw new CustomException("Emergency type, victim condition, and number of people are required");
        }
        if (dto.getNumberOfPeople() <= 0) {
            throw new CustomException("Number of people must be positive");
        }
    }

    private void applySeverity(VictimRequest victimRequest) {
        if (victimRequest.getEmergencyType() == null
                || victimRequest.getCondition() == null
                || victimRequest.getNumberOfPeople() == null
                || victimRequest.getNumberOfPeople() <= 0) {
            throw new CustomException("Emergency type, victim condition, and number of people are required");
        }
        double score = severityScoringService.calculateSeverity(
                victimRequest.getEmergencyType(),
                victimRequest.getCondition(),
                victimRequest.getNumberOfPeople()
        );
        victimRequest.setSeverityScore(score);
        victimRequest.setPriorityLevel(severityScoringService.calculatePriority(score));
    }

    private static int urgencyRank(VictimRequest request) {
        PriorityLevel priorityLevel = request.getPriorityLevel();
        return priorityLevel == null ? Integer.MAX_VALUE : priorityLevel.urgencyRank();
    }

    private boolean applyLocationUpdate(VictimRequest victimRequest, VictimRequestDTO dto, DisasterEvent disaster) {
        boolean accuracySpecified = dto.getLocationAccuracy() != null;
        boolean locationSpecified = dto.getLocationId() != null && !dto.getLocationId().isBlank();
        if (!accuracySpecified && !locationSpecified) {
            return false;
        }
        LocationAccuracy previousAccuracy = victimRequest.getLocationAccuracy();
        UUID previousLocationId = victimRequest.getLocation() == null ? null : victimRequest.getLocation().getId();
        LocationAccuracy nextAccuracy = accuracySpecified
                ? dto.getLocationAccuracy()
                : (previousAccuracy == null ? LocationAccuracy.EXACT : previousAccuracy);
        String requestedLocationId = locationSpecified
                ? dto.getLocationId()
                : (previousLocationId == null ? null : previousLocationId.toString());
        if (!nextAccuracy.needsPoint()) {
            requestedLocationId = null;
            if (locationSpecified) {
                throw new CustomException("A disaster-area or unknown location cannot store a victim pin");
            }
        }
        GeoLocation location = resolveVictimLocation(nextAccuracy, requestedLocationId, disaster);
        UUID nextLocationId = location == null ? null : location.getId();
        boolean changed = previousAccuracy != nextAccuracy
                || (previousLocationId == null ? nextLocationId != null : !previousLocationId.equals(nextLocationId));
        victimRequest.setLocationAccuracy(nextAccuracy);
        victimRequest.setLocation(location);
        return changed;
    }

    private GeoLocation resolveVictimLocation(LocationAccuracy accuracy, String locationId, DisasterEvent disaster) {
        boolean hasId = locationId != null && !locationId.isBlank();
        if (!accuracy.needsPoint()) {
            if (hasId) {
                throw new CustomException("A disaster-area or unknown location cannot store a victim pin");
            }
            return null;
        }
        if (!hasId) {
            throw new CustomException("Location is required");
        }
        GeoLocation location = geoLocationRepository.findById(parseId(locationId, "Location is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        if (disaster.getLocation() != null && disaster.getLocation().getId().equals(location.getId())) {
            throw new CustomException("Victim location must not reuse the disaster location");
        }
        return location;
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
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
