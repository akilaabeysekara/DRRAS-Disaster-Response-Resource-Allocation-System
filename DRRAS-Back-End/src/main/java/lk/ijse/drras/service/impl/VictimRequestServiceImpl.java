package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.VictimRequestDTO;
import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.PriorityLevel;
import lk.ijse.drras.enums.RequestStatus;
import lk.ijse.drras.enums.ReservationStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.repository.ResourceReservationRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.SeverityScoringService;
import lk.ijse.drras.service.VictimRequestService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VictimRequestServiceImpl implements VictimRequestService {

    private final VictimRequestRepository victimRequestRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final SeverityScoringService severityScoringService;
    private final ModelMapper modelMapper;
    private final ResourceReservationRepository resourceReservationRepository;

    private static final List<RequestStatus> OPEN_STATUSES = List.of(
            RequestStatus.PENDING,
            RequestStatus.ASSIGNED,
            RequestStatus.IN_PROGRESS
    );

    private static final Comparator<VictimRequest> OPEN_REQUEST_ORDER = Comparator
            .comparingInt(VictimRequestServiceImpl::urgencyRank)
            .thenComparing(VictimRequest::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(VictimRequest::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    //Create victim request
    @Override
    public VictimRequestDTO createVictimRequest(VictimRequestDTO dto) {

        requireSeverityInputs(dto);

        //Validate disaster event exists
        DisasterEvent disasterEvent = disasterEventRepository.findById(UUID.fromString(dto.getDisasterEventId()))
                .orElseThrow(() -> new CustomException("Disaster event not found"));

        //Validate location exists
        GeoLocation location = geoLocationRepository.findById(UUID.fromString(dto.getLocationId()))
                .orElseThrow(() -> new CustomException("Location not found"));

        VictimRequest victimRequest = modelMapper.map(dto, VictimRequest.class);

        victimRequest.setDisasterEvent(disasterEvent);
        victimRequest.setLocation(location);
        // Client values for score, priority, and status are ignored.
        victimRequest.setStatus(RequestStatus.PENDING);
        applySeverity(victimRequest);

        VictimRequest savedRequest = victimRequestRepository.save(victimRequest);

        return convertToDTO(savedRequest);
    }

    //Update victim request
    @Override
    public VictimRequestDTO updateVictimRequest(UUID id, VictimRequestDTO dto) {

        VictimRequest victimRequest = victimRequestRepository.findById(id)
                .orElseThrow(() -> new CustomException("Victim request not found"));

        // Reject an illegal move before any field is changed, so a failed update persists nothing.
        if (dto.getStatus() != null && dto.getStatus() != victimRequest.getStatus()) {
            if (victimRequest.getStatus() == null || !victimRequest.getStatus().canTransitionTo(dto.getStatus())) {
                throw new CustomException(
                        "Invalid victim request status transition from "
                                + victimRequest.getStatus() + " to " + dto.getStatus()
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

        //Track if severity-affecting fields are updated
        boolean recalculateSeverity = false;

        //Update fields safely. Score and priority are never copied from the client.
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

        //Update disaster event if provided
        if (dto.getDisasterEventId() != null && !dto.getDisasterEventId().equals(victimRequest.getDisasterEvent().getId().toString())) {
            DisasterEvent disasterEvent = disasterEventRepository.findById(UUID.fromString(dto.getDisasterEventId()))
                    .orElseThrow(() -> new CustomException("Disaster event not found"));
            victimRequest.setDisasterEvent(disasterEvent);
        }

        //Update location if provided
        if (dto.getLocationId() != null && !dto.getLocationId().equals(victimRequest.getLocation().getId().toString())) {
            GeoLocation location = geoLocationRepository.findById(UUID.fromString(dto.getLocationId()))
                    .orElseThrow(() -> new CustomException("Location not found"));
            victimRequest.setLocation(location);
        }

        if (recalculateSeverity) {
            applySeverity(victimRequest);
        }

        if (dto.getStatus() != null) {
            victimRequest.setStatus(dto.getStatus());
        }

        VictimRequest updatedRequest = victimRequestRepository.save(victimRequest);

        return convertToDTO(updatedRequest);
    }

    //Get victim request by ID
    @Override
    public VictimRequestDTO getVictimRequestById(UUID id) {

        VictimRequest victimRequest = victimRequestRepository.findById(id)
                .orElseThrow(() -> new CustomException("Victim request not found"));

        return convertToDTO(victimRequest);
    }

    //Get all victim requests
    @Override
    public List<VictimRequestDTO> getAllVictimRequests() {

        return victimRequestRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Open requests: higher urgency first, then earlier registration, then id
    @Override
    public List<VictimRequestDTO> getOpenVictimRequestsByPriority() {

        return victimRequestRepository.findByStatusIn(OPEN_STATUSES)
                .stream()
                .filter(request -> request.getStatus() != null && request.getStatus().isOpen())
                .sorted(OPEN_REQUEST_ORDER)
                .map(this::convertToDTO)
                .toList();
    }

    //Delete victim request
    @Override
    public void deleteVictimRequest(UUID id) {

        VictimRequest victimRequest = victimRequestRepository.findById(id)
                .orElseThrow(() -> new CustomException("Victim request not found"));

        victimRequestRepository.delete(victimRequest);
    }

    //Convert Entity -> DTO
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
        dto.setLocationId(victimRequest.getLocation().getId().toString());
        dto.setCreatedAt(victimRequest.getCreatedAt());
        dto.setUpdatedAt(victimRequest.getUpdatedAt());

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
}