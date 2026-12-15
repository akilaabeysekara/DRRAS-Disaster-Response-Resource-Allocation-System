package lk.ijse.drras.service.victim;
import lk.ijse.drras.service.ActingUser;
import lk.ijse.drras.service.geo.GeoLocationServiceImpl;


import jakarta.persistence.EntityManager;
import lk.ijse.drras.dto.victim.EmergencyRegistrationDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.dto.victim.VictimRequestEventDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterEventHistory;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.entity.victim.VictimRequestEvent;
import lk.ijse.drras.enums.disaster.DisasterEventType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationChangeKind;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.enums.victim.VictimRequestEventType;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.DisasterEventHistoryRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.victim.VictimRequestEventRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.service.disaster.SeverityScoringService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
    private final DisasterEventHistoryRepository disasterEventHistoryRepository;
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
        DisasterEvent disasterEvent = resolveDisaster(
                dto.getRegisterNewDisaster(),
                dto.getDisasterEventId(),
                dto.getEmergencyType(),
                dto.getDescription(),
                pinFrom(dto),
                null);

        LocationAccuracy accuracy = dto.getLocationAccuracy() == null
                ? LocationAccuracy.EXACT
                : dto.getLocationAccuracy();
        if (dto.getContactName() == null || dto.getContactName().isBlank()
                || dto.getContactNumber() == null || dto.getContactNumber().isBlank()) {
            throw new CustomException("Contact name and phone are required");
        }
        GeoLocation location = resolveRegistrationPin(accuracy, pinFrom(dto), disasterEvent, true);

        VictimRequest victimRequest = modelMapper.map(dto, VictimRequest.class);
        victimRequest.setDisasterEvent(disasterEvent);
        victimRequest.setLocation(location);
        victimRequest.setLocationAccuracy(accuracy);
        victimRequest.setCaptureSource(location == null ? null : dto.getLocationSource());
        victimRequest.setContactName(dto.getContactName().trim());
        victimRequest.setContactNumber(dto.getContactNumber().trim());
        victimRequest.setStatus(RequestStatus.PENDING);
        applySeverity(victimRequest);

        VictimRequest savedRequest = victimRequestRepository.save(victimRequest);
        record(savedRequest, VictimRequestEventType.CREATED, "Victim request registered.", null,
                initialCapture(savedRequest));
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
        DisasterEvent disasterEvent = resolveDisaster(
                dto.getRegisterNewDisaster(),
                dto.getDisasterEventId(),
                dto.getEmergencyType(),
                dto.getDescription(),
                pinFrom(dto),
                actor);
        GeoLocation location = resolveRegistrationPin(
                dto.getLocationAccuracy(), pinFrom(dto), disasterEvent, false);

        VictimRequest victimRequest = new VictimRequest();
        victimRequest.setDisasterEvent(disasterEvent);
        victimRequest.setLocation(location);
        victimRequest.setLocationAccuracy(dto.getLocationAccuracy());
        victimRequest.setCaptureSource(location == null ? null : dto.getLocationSource());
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
        record(savedRequest, VictimRequestEventType.CREATED, "Victim request registered.", actor,
                initialCapture(savedRequest));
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

        boolean openingDisaster = Boolean.TRUE.equals(dto.getRegisterNewDisaster());
        boolean hasDisasterId = dto.getDisasterEventId() != null && !dto.getDisasterEventId().isBlank();
        if (openingDisaster && hasDisasterId) {
            throw new CustomException("Choose a registered disaster or report one that is not registered yet");
        }
        UUID requestedDisasterId = hasDisasterId
                ? parseId(dto.getDisasterEventId(), "Disaster event is required")
                : null;
        boolean changingDisaster = requestedDisasterId != null && !requestedDisasterId.equals(currentDisasterId);

        User actor = actingUser.require();
        DisasterEvent destination = null;
        if (openingDisaster) {
            EmergencyType reportedType = dto.getEmergencyType();
            if (reportedType == null) {
                throw new CustomException("Emergency type is required");
            }
            if (dto.getDescription() == null || dto.getDescription().isBlank()) {
                throw new CustomException("Description is required");
            }
            destination = openUnregisteredDisaster(reportedType, dto.getDescription(), pinFrom(dto), actor);
            changingDisaster = !destination.getId().equals(currentDisasterId);
        } else if (changingDisaster) {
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
        LocationUpdate locationUpdate = applyLocationUpdate(victimRequest, dto, destination == null
                ? victimRequest.getDisasterEvent()
                : destination);
        if (victimRequest.getLocation() != null
                && victimRequest.getLocationAccuracy() != null
                && victimRequest.getLocationAccuracy().needsPoint()
                && victimRequest.getDisasterEvent().getLocation() != null
                && victimRequest.getDisasterEvent().getLocation().getId().equals(victimRequest.getLocation().getId())
                && (locationUpdate != null || changingDisaster)) {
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
        if (locationUpdate != null) {
            record(updatedRequest, VictimRequestEventType.LOCATION_CHANGED,
                    "Location updated to " + updatedRequest.getLocationAccuracy() + ".", actor,
                    locationUpdate.toCapture(updatedRequest.getCaptureSource()));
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
    public PageResponse<VictimRequestDTO> pageVictimRequests(Pageable pageable) {
        return PageResponse.of(victimRequestRepository.findAll(pageable), this::convertToDTO);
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
        if (disasterEvent.getStatus() == null || !disasterEvent.getStatus().acceptsRequests()) {
            throw new CustomException("Victim requests can only be registered for an active disaster");
        }
    }

    private DisasterEvent resolveDisaster(
            Boolean registerNewDisaster,
            String disasterEventId,
            EmergencyType emergencyType,
            String description,
            PinInput pin,
            User actor
    ) {
        boolean opening = Boolean.TRUE.equals(registerNewDisaster);
        boolean hasId = disasterEventId != null && !disasterEventId.isBlank();
        if (opening && hasId) {
            throw new CustomException("Choose a registered disaster or report one that is not registered yet");
        }
        if (opening) {
            if (emergencyType == null) {
                throw new CustomException("Emergency type is required");
            }
            if (description == null || description.isBlank()) {
                throw new CustomException("Description is required");
            }
            return openUnregisteredDisaster(emergencyType, description, pin, actor);
        }
        DisasterEvent disasterEvent = disasterEventRepository
                .findByIdForUpdate(parseId(disasterEventId, "Disaster event is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
        requireOpenDisaster(disasterEvent);
        return disasterEvent;
    }

    /**
     * A victim can meet a disaster before staff have registered it. The report becomes
     * an unverified event, with its own location, so later requests can select it.
     */
    private DisasterEvent openUnregisteredDisaster(
            EmergencyType emergencyType,
            String description,
            PinInput pin,
            User actor
    ) {
        if (!pin.hasCoordinates()) {
            throw new CustomException("A map location is required when the disaster is not registered yet");
        }
        GeoLocation location = savePin(
                pin.latitude(), pin.longitude(), pin.address(), pin.district(), pin.province());
        DisasterEvent event = new DisasterEvent();
        event.setDisasterType(emergencyType);
        event.setDescription(description.trim());
        event.setStartTime(LocalDateTime.now());
        event.setStatus(DisasterStatus.UNVERIFIED);
        event.setLocation(location);
        DisasterEvent saved = disasterEventRepository.save(event);

        DisasterEventHistory history = new DisasterEventHistory();
        history.setDisasterEvent(saved);
        history.setEventType(DisasterEventType.REGISTERED);
        history.setMessage("Reported by a victim before the disaster was registered.");
        history.setActor(actor);
        disasterEventHistoryRepository.save(history);
        return saved;
    }

    /**
     * Sees missions committed while this transaction waited for the request lock.
     * A plain exists() can miss them under repeatable read. The query locks mission
     * rows only, after the request lock, so it does not take the team lock.
     */
    private boolean hasActiveMission(UUID requestId) {
        return !rescueMissionRepository.lockActiveIds(requestId).isEmpty();
    }

    public void recordStatusChange(VictimRequest request, RequestStatus previous, RequestStatus next, User actor) {
        record(
                request,
                VictimRequestEventType.STATUS_CHANGED,
                "Status changed from " + previous + " to " + next + ".",
                actor
        );
    }

    private void record(VictimRequest request, VictimRequestEventType type, String message, User actor) {
        record(request, type, message, actor, null);
    }

    private void record(
            VictimRequest request,
            VictimRequestEventType type,
            String message,
            User actor,
            LocationCapture capture
    ) {
        if (capture != null && capture.kind() == LocationChangeKind.STAFF_CORRECTION && actor == null) {
            throw new CustomException("Authenticated staff user is required");
        }
        VictimRequestEvent event = new VictimRequestEvent();
        event.setVictimRequest(request);
        event.setEventType(type);
        event.setMessage(message);
        event.setActor(actor);
        if (capture != null) {
            event.setChangeKind(capture.kind());
            event.setPreviousLatitude(capture.previousLatitude());
            event.setPreviousLongitude(capture.previousLongitude());
            event.setNewLatitude(capture.newLatitude());
            event.setNewLongitude(capture.newLongitude());
            event.setPreviousAccuracy(capture.previousAccuracy());
            event.setNewAccuracy(capture.newAccuracy());
            event.setCaptureSource(capture.captureSource());
            event.setReason(capture.reason());
        }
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
        dto.setCaptureSource(victimRequest.getCaptureSource());
        if (victimRequest.getLocation() != null) {
            dto.setLatitude(victimRequest.getLocation().getLatitude());
            dto.setLongitude(victimRequest.getLocation().getLongitude());
            dto.setDistrict(victimRequest.getLocation().getDistrict());
            dto.setProvince(victimRequest.getLocation().getProvince());
        }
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
        dto.setChangeKind(event.getChangeKind());
        dto.setPreviousLatitude(event.getPreviousLatitude());
        dto.setPreviousLongitude(event.getPreviousLongitude());
        dto.setNewLatitude(event.getNewLatitude());
        dto.setNewLongitude(event.getNewLongitude());
        dto.setPreviousAccuracy(event.getPreviousAccuracy());
        dto.setNewAccuracy(event.getNewAccuracy());
        dto.setCaptureSource(event.getCaptureSource());
        dto.setReason(event.getReason());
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

    private LocationUpdate applyLocationUpdate(VictimRequest victimRequest, VictimRequestDTO dto, DisasterEvent disaster) {
        boolean accuracySpecified = dto.getLocationAccuracy() != null;
        boolean locationSpecified = hasText(dto.getLocationId());
        boolean coordinatesSpecified = dto.getLatitude() != null || dto.getLongitude() != null;
        boolean textSpecified = hasText(dto.getAddress()) || hasText(dto.getDistrict()) || hasText(dto.getProvince());
        boolean sourceSpecified = dto.getLocationSource() != null;
        if (!accuracySpecified && !locationSpecified && !coordinatesSpecified && !textSpecified && !sourceSpecified) {
            return null;
        }

        LocationAccuracy previousAccuracy = victimRequest.getLocationAccuracy();
        GeoLocation previousLocation = victimRequest.getLocation();
        UUID previousLocationId = previousLocation == null ? null : previousLocation.getId();
        LocationAccuracy nextAccuracy = accuracySpecified
                ? dto.getLocationAccuracy()
                : (previousAccuracy == null ? LocationAccuracy.EXACT : previousAccuracy);

        if (!nextAccuracy.needsPoint()) {
            if (locationSpecified || coordinatesSpecified || textSpecified || sourceSpecified) {
                throw new CustomException("A disaster-area or unknown location cannot store a victim pin");
            }
            if (previousAccuracy == nextAccuracy && previousLocation == null) {
                return null;
            }
            String reason = requireReason(dto.getLocationChangeReason());
            victimRequest.setLocationAccuracy(nextAccuracy);
            victimRequest.setLocation(null);
            return new LocationUpdate(previousLocation, null, previousAccuracy, nextAccuracy, reason);
        }

        if (coordinatesSpecified && locationSpecified) {
            throw new CustomException("Send either an existing location or inline coordinates");
        }

        GeoLocation nextLocation = previousLocation;
        if (coordinatesSpecified) {
            GeoLocationServiceImpl.requireCoordinate(dto.getLatitude(), dto.getLongitude());
            if (previousLocation != null && samePoint(previousLocation, dto.getLatitude(), dto.getLongitude())) {
                nextLocation = previousLocation;
            } else {
                nextLocation = savePin(
                        dto.getLatitude(),
                        dto.getLongitude(),
                        dto.getAddress(),
                        dto.getDistrict(),
                        dto.getProvince()
                );
            }
        } else if (locationSpecified) {
            GeoLocation source = geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
            if (disaster.getLocation() != null && disaster.getLocation().getId().equals(source.getId())) {
                throw new CustomException("Victim location must not reuse the disaster location");
            }
            if (previousLocationId != null && previousLocationId.equals(source.getId())) {
                nextLocation = previousLocation;
            } else {
                nextLocation = copyPin(source);
            }
        } else if (previousLocation == null) {
            throw new CustomException("Location is required");
        }

        UUID nextLocationId = nextLocation == null ? null : nextLocation.getId();
        boolean changed = previousAccuracy != nextAccuracy
                || (previousLocationId == null ? nextLocationId != null : !previousLocationId.equals(nextLocationId));
        if (!changed) {
            return null;
        }
        if (victimRequest.getCaptureSource() == null) {
            if (dto.getLocationSource() == null) {
                throw new CustomException("Location source is required");
            }
            victimRequest.setCaptureSource(dto.getLocationSource());
        }
        String reason = requireReason(dto.getLocationChangeReason());
        victimRequest.setLocationAccuracy(nextAccuracy);
        victimRequest.setLocation(nextLocation);
        return new LocationUpdate(previousLocation, nextLocation, previousAccuracy, nextAccuracy, reason);
    }

    private GeoLocation resolveRegistrationPin(
            LocationAccuracy accuracy,
            PinInput pin,
            DisasterEvent disaster,
            boolean publicRegistration
    ) {
        if (publicRegistration && pin.hasLocationId() && accuracy.needsPoint()) {
            throw new CustomException("Public registration cannot use an existing location");
        }
        if (!accuracy.needsPoint()) {
            if (pin.hasAnyPinField()) {
                throw new CustomException("A disaster-area or unknown location cannot store a victim pin");
            }
            return null;
        }
        if (pin.locationSource() == null) {
            throw new CustomException("Location source is required");
        }
        if (pin.hasLocationId() && pin.hasCoordinates()) {
            throw new CustomException("Send either an existing location or inline coordinates");
        }
        if (pin.hasLocationId()) {
            GeoLocation source = geoLocationRepository.findById(parseId(pin.locationId(), "Location is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
            if (disaster.getLocation() != null && disaster.getLocation().getId().equals(source.getId())) {
                throw new CustomException("Victim location must not reuse the disaster location");
            }
            return copyPin(source);
        }
        if (!pin.hasCoordinates()) {
            throw new CustomException("Location is required");
        }
        return savePin(pin.latitude(), pin.longitude(), pin.address(), pin.district(), pin.province());
    }

    private GeoLocation savePin(
            Double latitude,
            Double longitude,
            String address,
            String district,
            String province
    ) {
        GeoLocationServiceImpl.requireCoordinate(latitude, longitude);
        GeoLocation location = new GeoLocation();
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAddress(requirePiece(address, "Address is required", "Address must not exceed 255 characters", 255));
        location.setDistrict(requirePiece(district, "District is required", "District and province must not exceed 100 characters", 100));
        location.setProvince(requirePiece(province, "Province is required", "District and province must not exceed 100 characters", 100));
        return geoLocationRepository.save(location);
    }

    private GeoLocation copyPin(GeoLocation source) {
        GeoLocationServiceImpl.requireCoordinate(source.getLatitude(), source.getLongitude());
        GeoLocation copy = new GeoLocation();
        copy.setLatitude(source.getLatitude());
        copy.setLongitude(source.getLongitude());
        copy.setAddress(source.getAddress());
        copy.setDistrict(source.getDistrict());
        copy.setProvince(source.getProvince());
        return geoLocationRepository.save(copy);
    }

    private static LocationCapture initialCapture(VictimRequest request) {
        if (request.getLocation() == null) {
            return null;
        }
        return new LocationCapture(
                LocationChangeKind.INITIAL_CAPTURE,
                null,
                null,
                null,
                request.getLocation().getLatitude(),
                request.getLocation().getLongitude(),
                request.getLocationAccuracy(),
                request.getCaptureSource(),
                null
        );
    }

    private static PinInput pinFrom(VictimRequestDTO dto) {
        return new PinInput(
                dto.getLocationId(),
                dto.getLatitude(),
                dto.getLongitude(),
                dto.getAddress(),
                dto.getDistrict(),
                dto.getProvince(),
                dto.getLocationSource()
        );
    }

    private static PinInput pinFrom(EmergencyRegistrationDTO dto) {
        return new PinInput(
                dto.getLocationId(),
                dto.getLatitude(),
                dto.getLongitude(),
                dto.getAddress(),
                dto.getDistrict(),
                dto.getProvince(),
                dto.getLocationSource()
        );
    }

    private static String requireReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CustomException("A location correction reason is required");
        }
        String trimmed = reason.trim();
        if (trimmed.length() > 255) {
            throw new CustomException("Location change reason must not exceed 255 characters");
        }
        return trimmed;
    }

    private static String requirePiece(String value, String missingMessage, String lengthMessage, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new CustomException(missingMessage);
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new CustomException(lengthMessage);
        }
        return trimmed;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static boolean samePoint(GeoLocation location, Double latitude, Double longitude) {
        return Double.compare(location.getLatitude(), latitude) == 0
                && Double.compare(location.getLongitude(), longitude) == 0;
    }

    private record PinInput(
            String locationId,
            Double latitude,
            Double longitude,
            String address,
            String district,
            String province,
            LocationSource locationSource
    ) {
        private boolean hasLocationId() {
            return locationId != null && !locationId.isBlank();
        }

        private boolean hasCoordinates() {
            return latitude != null || longitude != null;
        }

        private boolean hasAnyPinField() {
            return hasLocationId()
                    || hasCoordinates()
                    || hasText(address)
                    || hasText(district)
                    || hasText(province)
                    || locationSource != null;
        }
    }

    private record LocationCapture(
            LocationChangeKind kind,
            Double previousLatitude,
            Double previousLongitude,
            LocationAccuracy previousAccuracy,
            Double newLatitude,
            Double newLongitude,
            LocationAccuracy newAccuracy,
            LocationSource captureSource,
            String reason
    ) {
    }

    private record LocationUpdate(
            GeoLocation previousLocation,
            GeoLocation newLocation,
            LocationAccuracy previousAccuracy,
            LocationAccuracy newAccuracy,
            String reason
    ) {
        private LocationCapture toCapture(LocationSource captureSource) {
            return new LocationCapture(
                    LocationChangeKind.STAFF_CORRECTION,
                    previousLocation == null ? null : previousLocation.getLatitude(),
                    previousLocation == null ? null : previousLocation.getLongitude(),
                    previousAccuracy,
                    newLocation == null ? null : newLocation.getLatitude(),
                    newLocation == null ? null : newLocation.getLongitude(),
                    newAccuracy,
                    captureSource,
                    reason
            );
        }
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
