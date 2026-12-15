package lk.ijse.drras.service.rescue.impl;
import lk.ijse.drras.service.rescue.RescueMissionService;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.victim.VictimRequestService;


import lk.ijse.drras.dto.rescue.RescueMissionDTO;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.rescue.RescueUpdate;
import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.repository.rescue.RescueUpdateRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class RescueMissionServiceImpl implements RescueMissionService {

    private static final List<RescueStatus> ACTIVE = List.of(RescueStatus.PENDING, RescueStatus.IN_PROGRESS);
    private static final List<ReservationStatus> LINKABLE = List.of(ReservationStatus.ACTIVE, ReservationStatus.ALLOCATED);
    private static final List<RequestStatus> REQUEST_FLOW = List.of(
            RequestStatus.PENDING,
            RequestStatus.ASSIGNED,
            RequestStatus.IN_PROGRESS,
            RequestStatus.COMPLETED
    );

    private final RescueMissionRepository rescueMissionRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final ResourceReservationRepository resourceReservationRepository;
    private final RescueUpdateRepository rescueUpdateRepository;
    private final ModelMapper modelMapper;
    private final VictimRequestService victimRequestService;
    private final ActingUser actingUser;

    @Override
    @Transactional
    public void saveRescueMission(RescueMissionDTO dto) {
        UUID teamId = parseId(dto.getRescueTeamId(), "Rescue team ID is required");
        UUID requestId = parseId(dto.getVictimRequestId(), "Victim request ID is required");

        RescueTeam team = rescueTeamRepository.findByIdForUpdate(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));
        VictimRequest request = victimRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Victim Request Not Found"));

        requireAssignable(team, request);
        if (rescueMissionRepository.existsByRescueTeam_IdAndStatusIn(team.getId(), ACTIVE)) {
            throw new CustomException("Rescue team is already assigned to an active mission");
        }
        if (rescueMissionRepository.existsByVictimRequest_IdAndStatusIn(request.getId(), ACTIVE)) {
            throw new CustomException("Victim request already has an active rescue mission");
        }

        RescueMission mission = new RescueMission();
        mission.setRescueTeam(team);
        mission.setVictimRequest(request);
        mission.setNotes(dto.getNotes());
        mission.setStatus(RescueStatus.PENDING);
        mission.setReservations(new HashSet<>());
        linkReservations(mission, request, dto.getReservationIds());

        RequestStatus requestStatus = moveRequest(request, RequestStatus.ASSIGNED, false);
        RescueMission saved = rescueMissionRepository.save(mission);
        record(saved, "Rescue team assigned. Victim request is " + requestStatus + ".");
    }

    @Override
    @Transactional
    public void updateRescueMission(UUID id, RescueMissionDTO dto) {
        UUID teamId = rescueMissionRepository.findTeamIdById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));
        UUID requestId = rescueMissionRepository.findRequestIdById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        RescueTeam team = rescueTeamRepository.findByIdForUpdate(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));
        VictimRequest request = victimRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Victim Request Not Found"));
        RescueMission mission = rescueMissionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        if (dto.getStatus() == null) {
            throw new CustomException("Rescue status is required");
        }
        if (dto.getRescueTeamId() != null && !dto.getRescueTeamId().equals(team.getId().toString())) {
            throw new CustomException("Rescue mission team cannot be changed");
        }
        if (dto.getVictimRequestId() != null && !dto.getVictimRequestId().equals(request.getId().toString())) {
            throw new CustomException("Rescue mission victim request cannot be changed");
        }
        if (dto.getStatus() != mission.getStatus()
                && (mission.getStatus() == null || !mission.getStatus().canTransitionTo(dto.getStatus()))) {
            throw new CustomException(
                    "Invalid rescue mission status transition from " + mission.getStatus() + " to " + dto.getStatus()
            );
        }

        if (dto.getNotes() != null) {
            mission.setNotes(dto.getNotes());
        }
        linkReservations(mission, request, dto.getReservationIds());

        if (dto.getStatus() == mission.getStatus()) {
            rescueMissionRepository.save(mission);
            return;
        }

        RescueStatus next = dto.getStatus();
        if ((next == RescueStatus.IN_PROGRESS || next == RescueStatus.COMPLETED)
                && (request.getStatus() == null || !request.getStatus().isOpen())) {
            throw new CustomException("Rescue mission cannot progress for a closed victim request");
        }

        mission.setStatus(next);
        String history = switch (next) {
            case IN_PROGRESS -> {
                RequestStatus status = moveRequest(request, RequestStatus.IN_PROGRESS, false);
                yield "Rescue mission started. Victim request is " + status + ".";
            }
            case COMPLETED -> {
                boolean allocated = resourceReservationRepository.existsByVictimRequest_IdAndStatus(
                        request.getId(), ReservationStatus.ALLOCATED);
                RequestStatus status = moveRequest(request, RequestStatus.COMPLETED, allocated);
                yield allocated && status == RequestStatus.COMPLETED
                        ? "Rescue mission completed and the victim request was completed."
                        : "Rescue mission completed. Victim request remains open until a verified resource allocation exists.";
            }
            case FAILED -> "Rescue mission failed and the team was released.";
            case PENDING -> "Rescue mission remains pending.";
        };
        rescueMissionRepository.save(mission);
        record(mission, history);
    }

    @Override
    @Transactional
    public void deleteRescueMission(UUID id) {
        if (!rescueMissionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rescue Mission Not Found");
        }
        if (rescueUpdateRepository.existsByRescueMission_Id(id)) {
            throw new CustomException("Rescue mission history cannot be deleted");
        }
        rescueMissionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RescueMissionDTO getSelectedRescueMission(UUID id) {
        RescueMission rescueMission = rescueMissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));
        return toDto(rescueMission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RescueMissionDTO> getAllRescueMissions() {
        return rescueMissionRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RescueMissionDTO> pageRescueMissions(Pageable pageable) {
        return PageResponse.of(rescueMissionRepository.findAll(pageable), this::toDto);
    }

    private void requireAssignable(RescueTeam team, VictimRequest request) {
        if (request.getStatus() == null || !request.getStatus().isOpen()) {
            throw new CustomException("Rescue teams can only be assigned to an open victim request");
        }
        if (request.getNumberOfPeople() == null || request.getNumberOfPeople() <= 0) {
            throw new CustomException("Number of people must be positive");
        }
        if (!Boolean.TRUE.equals(team.getAvailable())) {
            throw new CustomException("Rescue team is not available");
        }
        if (team.getCapacity() == null || team.getCapacity() < request.getNumberOfPeople()) {
            throw new CustomException("Rescue team capacity is below the number of people");
        }
        TeamAssignmentPolicy.requireSuitable(team.getTeamType(), request.getAssistanceType());
    }

    private void linkReservations(RescueMission mission, VictimRequest request, List<String> requestedIds) {
        if (mission.getReservations() == null) {
            mission.setReservations(new HashSet<>());
        }
        if (requestedIds != null) {
            for (String rawId : requestedIds) {
                ResourceReservation reservation = resourceReservationRepository.findById(parseId(rawId, "Resource reservation ID is required"))
                        .orElseThrow(() -> new ResourceNotFoundException("Resource reservation not found"));
                if (reservation.getVictimRequest() == null
                        || !request.getId().equals(reservation.getVictimRequest().getId())) {
                    throw new CustomException("Resource reservation does not belong to this victim request");
                }
                if (reservation.getStatus() != ReservationStatus.ACTIVE
                        && reservation.getStatus() != ReservationStatus.ALLOCATED) {
                    throw new CustomException("Only active or allocated reservations can be linked to a rescue mission");
                }
                mission.getReservations().add(reservation);
            }
        }
        mission.getReservations().addAll(resourceReservationRepository.findByVictimRequest_IdAndStatusIn(
                request.getId(), LINKABLE));
    }

    private RequestStatus moveRequest(VictimRequest request, RequestStatus target, boolean allowCompletion) {
        RequestStatus previous = request.getStatus();
        RequestStatus status = previous;
        if (status == null || status == target || !status.isOpen()) {
            return status;
        }
        int start = REQUEST_FLOW.indexOf(status);
        int end = REQUEST_FLOW.indexOf(target);
        if (start < 0 || end <= start) {
            return status;
        }
        for (RequestStatus step : REQUEST_FLOW.subList(start + 1, end + 1)) {
            if (step == RequestStatus.COMPLETED && !allowCompletion) {
                break;
            }
            if (!status.canTransitionTo(step)) {
                throw new CustomException(
                        "Invalid victim request status transition from " + status + " to " + step
                );
            }
            status = step;
        }
        if (status == previous) {
            return status;
        }
        request.setStatus(status);
        victimRequestRepository.save(request);
        User actor = actingUser.require();
        victimRequestService.recordStatusChange(request, previous, status, actor);
        return status;
    }

    private void record(RescueMission mission, String message) {
        RescueUpdate update = new RescueUpdate();
        update.setRescueMission(mission);
        update.setMessage(message);
        rescueUpdateRepository.save(update);
    }

    private RescueMissionDTO toDto(RescueMission mission) {
        RescueMissionDTO dto = modelMapper.map(mission, RescueMissionDTO.class);
        dto.setId(mission.getId().toString());
        dto.setRescueTeamId(mission.getRescueTeam().getId().toString());
        dto.setVictimRequestId(mission.getVictimRequest().getId().toString());
        dto.setReservationIds(mission.getReservations().stream()
                .map(reservation -> reservation.getId().toString())
                .sorted()
                .toList());
        return dto;
    }

    private static UUID parseId(String rawId, String message) {
        if (rawId == null || rawId.isBlank()) {
            throw new CustomException(message);
        }
        return UUID.fromString(rawId);
    }
}
