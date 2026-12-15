package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.rescue.impl.RescueMissionServiceImpl;
import lk.ijse.drras.service.victim.VictimRequestService;


import lk.ijse.drras.dto.rescue.RescueMissionDTO;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.rescue.RescueUpdate;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lk.ijse.drras.enums.rescue.TeamType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.repository.rescue.RescueUpdateRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RescueMissionServiceImplTest {

    @Mock private RescueMissionRepository rescueMissionRepository;
    @Mock private RescueTeamRepository rescueTeamRepository;
    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private ResourceReservationRepository resourceReservationRepository;
    @Mock private RescueUpdateRepository rescueUpdateRepository;
    @Mock private VictimRequestService victimRequestService;
    @Mock private ActingUser actingUser;

    private RescueMissionServiceImpl service;
    private final User actor = actor();

    private final UUID teamId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID requestId = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private final UUID missionId = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @BeforeEach
    void setUp() {
        service = new RescueMissionServiceImpl(
                rescueMissionRepository,
                rescueTeamRepository,
                victimRequestRepository,
                resourceReservationRepository,
                rescueUpdateRepository,
                new ModelMapper(),
                victimRequestService,
                actingUser
        );
    }

    @Test
    void assignStartsPendingAndMovesTheRequestToAssigned() {
        RescueTeam team = team(TeamType.MEDICAL, 5, true);
        VictimRequest request = request(RequestStatus.PENDING, AssistanceType.MEDICAL, 5);
        stubAssignment(team, request);
        when(rescueMissionRepository.save(any())).thenAnswer(invocation -> {
            RescueMission mission = invocation.getArgument(0);
            mission.setId(missionId);
            return mission;
        });

        RescueMissionDTO dto = missionDto(RescueStatus.COMPLETED);
        service.saveRescueMission(dto);

        ArgumentCaptor<RescueMission> saved = ArgumentCaptor.forClass(RescueMission.class);
        verify(rescueMissionRepository).save(saved.capture());
        assertThat(saved.getValue().getStatus()).isEqualTo(RescueStatus.PENDING);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.ASSIGNED);
        ArgumentCaptor<RescueUpdate> history = ArgumentCaptor.forClass(RescueUpdate.class);
        verify(rescueUpdateRepository).save(history.capture());
        assertThat(history.getValue().getMessage()).isEqualTo("Rescue team assigned. Victim request is ASSIGNED.");
        verify(victimRequestService).recordStatusChange(request, RequestStatus.PENDING, RequestStatus.ASSIGNED, actor);
    }

    @Test
    void assignRejectsUnavailableUndersizedUnsuitableAndConflictingTeams() {
        RescueTeam team = team(TeamType.NGO, 2, false);
        VictimRequest request = request(RequestStatus.PENDING, AssistanceType.MEDICAL, 5);
        when(rescueTeamRepository.findByIdForUpdate(teamId)).thenReturn(Optional.of(team));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> service.saveRescueMission(missionDto(RescueStatus.PENDING)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Rescue team is not available");

        team.setAvailable(true);
        assertThatThrownBy(() -> service.saveRescueMission(missionDto(RescueStatus.PENDING)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Rescue team capacity is below the number of people");

        team.setCapacity(5);
        assertThatThrownBy(() -> service.saveRescueMission(missionDto(RescueStatus.PENDING)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Rescue team is not suitable for this assistance type");

        team.setTeamType(TeamType.MEDICAL);
        when(rescueMissionRepository.existsByRescueTeam_IdAndStatusIn(teamId, List.of(RescueStatus.PENDING, RescueStatus.IN_PROGRESS)))
                .thenReturn(true);
        assertThatThrownBy(() -> service.saveRescueMission(missionDto(RescueStatus.PENDING)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Rescue team is already assigned to an active mission");

        verify(rescueMissionRepository, never()).save(any());
    }

    @Test
    void statusFollowsTheMissionWorkflowAndCompletesTheRequestOnlyAfterAllocation() {
        RescueTeam team = team(TeamType.MEDICAL, 5, true);
        VictimRequest request = request(RequestStatus.ASSIGNED, AssistanceType.MEDICAL, 5);
        RescueMission mission = mission(team, request, RescueStatus.PENDING);
        stubUpdate(team, request, mission);
        when(resourceReservationRepository.findByVictimRequest_IdAndStatusIn(any(), any())).thenReturn(List.of());

        assertThatThrownBy(() -> service.updateRescueMission(missionId, missionDto(RescueStatus.COMPLETED)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Invalid rescue mission status transition from PENDING to COMPLETED");
        assertThat(mission.getStatus()).isEqualTo(RescueStatus.PENDING);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.ASSIGNED);

        service.updateRescueMission(missionId, missionDto(RescueStatus.IN_PROGRESS));
        assertThat(mission.getStatus()).isEqualTo(RescueStatus.IN_PROGRESS);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.IN_PROGRESS);
        verify(victimRequestService).recordStatusChange(request, RequestStatus.ASSIGNED, RequestStatus.IN_PROGRESS, actor);

        service.updateRescueMission(missionId, missionDto(RescueStatus.COMPLETED));
        assertThat(mission.getStatus()).isEqualTo(RescueStatus.COMPLETED);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.IN_PROGRESS);

        mission.setStatus(RescueStatus.IN_PROGRESS);
        request.setStatus(RequestStatus.IN_PROGRESS);
        when(resourceReservationRepository.existsByVictimRequest_IdAndStatus(requestId, ReservationStatus.ALLOCATED))
                .thenReturn(true);
        service.updateRescueMission(missionId, missionDto(RescueStatus.COMPLETED));
        assertThat(mission.getStatus()).isEqualTo(RescueStatus.COMPLETED);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.COMPLETED);
    }

    @Test
    void failureReleasesTheTeamWithoutClosingTheRequest() {
        RescueTeam team = team(TeamType.MEDICAL, 5, true);
        VictimRequest request = request(RequestStatus.ASSIGNED, AssistanceType.MEDICAL, 5);
        RescueMission mission = mission(team, request, RescueStatus.PENDING);
        stubUpdate(team, request, mission);
        when(resourceReservationRepository.findByVictimRequest_IdAndStatusIn(any(), any())).thenReturn(List.of());

        service.updateRescueMission(missionId, missionDto(RescueStatus.FAILED));

        assertThat(mission.getStatus()).isEqualTo(RescueStatus.FAILED);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.ASSIGNED);
        verify(victimRequestService, never()).recordStatusChange(any(), any(), any(), any());
    }

    @Test
    void assignmentRollsBackWhenTheStatusEventCannotBeRecorded() {
        RescueTeam team = team(TeamType.MEDICAL, 5, true);
        VictimRequest request = request(RequestStatus.PENDING, AssistanceType.MEDICAL, 5);
        stubAssignment(team, request);
        doThrow(new RuntimeException("event failed")).when(victimRequestService)
                .recordStatusChange(any(), any(), any(), any());

        assertThatThrownBy(() -> service.saveRescueMission(missionDto(RescueStatus.PENDING)))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("event failed");
        verify(rescueMissionRepository, never()).save(any());
    }

    private void stubAssignment(RescueTeam team, VictimRequest request) {
        when(rescueTeamRepository.findByIdForUpdate(teamId)).thenReturn(Optional.of(team));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(request));
        when(resourceReservationRepository.findByVictimRequest_IdAndStatusIn(any(), any())).thenReturn(List.of());
        when(victimRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(actingUser.require()).thenReturn(actor);
    }

    private void stubUpdate(RescueTeam team, VictimRequest request, RescueMission mission) {
        when(rescueMissionRepository.findTeamIdById(missionId)).thenReturn(Optional.of(teamId));
        when(rescueMissionRepository.findRequestIdById(missionId)).thenReturn(Optional.of(requestId));
        when(rescueTeamRepository.findByIdForUpdate(teamId)).thenReturn(Optional.of(team));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(request));
        when(rescueMissionRepository.findByIdForUpdate(missionId)).thenReturn(Optional.of(mission));
        lenient().when(victimRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(actingUser.require()).thenReturn(actor);
        when(rescueMissionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private RescueMissionDTO missionDto(RescueStatus status) {
        RescueMissionDTO dto = new RescueMissionDTO();
        dto.setStatus(status);
        dto.setRescueTeamId(teamId.toString());
        dto.setVictimRequestId(requestId.toString());
        dto.setNotes("Night search");
        return dto;
    }

    private static User actor() {
        User user = new User();
        user.setId(UUID.fromString("44444444-4444-4444-4444-444444444444"));
        return user;
    }

    private RescueTeam team(TeamType type, int capacity, boolean available) {
        RescueTeam team = new RescueTeam();
        team.setId(teamId);
        team.setTeamName("Unit 1");
        team.setTeamType(type);
        team.setCapacity(capacity);
        team.setAvailable(available);
        return team;
    }

    private VictimRequest request(RequestStatus status, AssistanceType assistanceType, int people) {
        VictimRequest request = new VictimRequest();
        request.setId(requestId);
        request.setStatus(status);
        request.setAssistanceType(assistanceType);
        request.setNumberOfPeople(people);
        return request;
    }

    private RescueMission mission(RescueTeam team, VictimRequest request, RescueStatus status) {
        RescueMission mission = new RescueMission();
        mission.setId(missionId);
        mission.setRescueTeam(team);
        mission.setVictimRequest(request);
        mission.setStatus(status);
        return mission;
    }
}
