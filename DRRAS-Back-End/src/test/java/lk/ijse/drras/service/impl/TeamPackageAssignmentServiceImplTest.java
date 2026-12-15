package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.rescue.impl.TeamPackageAssignmentServiceImpl;


import lk.ijse.drras.dto.rescue.TeamPackageAssignmentDTO;
import lk.ijse.drras.entity.distribution.AidPackage;
import lk.ijse.drras.entity.distribution.AidPackageItem;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.rescue.TeamPackageAssignment;
import lk.ijse.drras.enums.distribution.AidPackageType;
import lk.ijse.drras.enums.rescue.TeamPackageStatus;
import lk.ijse.drras.enums.rescue.TeamType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.distribution.AidPackageItemRepository;
import lk.ijse.drras.repository.distribution.AidPackageRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.repository.rescue.TeamPackageAssignmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamPackageAssignmentServiceImplTest {

    @Mock private TeamPackageAssignmentRepository assignmentRepository;
    @Mock private RescueTeamRepository rescueTeamRepository;
    @Mock private AidPackageRepository aidPackageRepository;
    @Mock private AidPackageItemRepository aidPackageItemRepository;

    private TeamPackageAssignmentServiceImpl service;

    private final UUID teamId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID packageId = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private final UUID assignmentId = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @BeforeEach
    void setUp() {
        service = new TeamPackageAssignmentServiceImpl(
                assignmentRepository, rescueTeamRepository, aidPackageRepository, aidPackageItemRepository);
    }

    @Test
    void assignsAPackageToAFreeTeam() {
        when(rescueTeamRepository.findByIdForUpdate(teamId)).thenReturn(Optional.of(team()));
        when(aidPackageRepository.findById(packageId)).thenReturn(Optional.of(pack()));
        when(aidPackageItemRepository.findByAidPackage_Id(packageId)).thenReturn(List.of(new AidPackageItem()));
        when(assignmentRepository.existsByRescueTeam_IdAndStatus(teamId, TeamPackageStatus.ASSIGNED)).thenReturn(false);
        when(assignmentRepository.save(any())).thenAnswer(invocation -> {
            TeamPackageAssignment saved = invocation.getArgument(0);
            saved.setId(assignmentId);
            return saved;
        });

        TeamPackageAssignmentDTO created = service.assign(request(1));

        assertThat(created.getStatus()).isEqualTo(TeamPackageStatus.ASSIGNED);
        assertThat(created.getTeamName()).isEqualTo("Colombo medical");
        assertThat(created.getPackageName()).isEqualTo("Water pack");
        assertThat(created.getPackageCount()).isEqualTo(1);
    }

    @Test
    void refusesASecondOpenAssignment() {
        when(rescueTeamRepository.findByIdForUpdate(teamId)).thenReturn(Optional.of(team()));
        when(aidPackageRepository.findById(packageId)).thenReturn(Optional.of(pack()));
        when(aidPackageItemRepository.findByAidPackage_Id(packageId)).thenReturn(List.of(new AidPackageItem()));
        when(assignmentRepository.existsByRescueTeam_IdAndStatus(teamId, TeamPackageStatus.ASSIGNED)).thenReturn(true);

        assertThatThrownBy(() -> service.assign(request(2)))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("already carries an aid package");
        verify(assignmentRepository, never()).save(any());
    }

    @Test
    void refusesAPackageWithNoResources() {
        when(rescueTeamRepository.findByIdForUpdate(teamId)).thenReturn(Optional.of(team()));
        when(aidPackageRepository.findById(packageId)).thenReturn(Optional.of(pack()));
        when(aidPackageItemRepository.findByAidPackage_Id(packageId)).thenReturn(List.of());

        assertThatThrownBy(() -> service.assign(request(1)))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("no resources");
    }

    @Test
    void completingAnAssignmentReleasesTheTeam() {
        TeamPackageAssignment open = assignment();
        when(assignmentRepository.findByIdForUpdate(assignmentId)).thenReturn(Optional.of(open));
        when(assignmentRepository.save(open)).thenReturn(open);

        TeamPackageAssignmentDTO dto = request(1);
        dto.setStatus(TeamPackageStatus.COMPLETED);
        TeamPackageAssignmentDTO updated = service.updateStatus(assignmentId, dto);

        assertThat(updated.getStatus()).isEqualTo(TeamPackageStatus.COMPLETED);
        ArgumentCaptor<TeamPackageAssignment> saved = ArgumentCaptor.forClass(TeamPackageAssignment.class);
        verify(assignmentRepository).save(saved.capture());
        assertThat(saved.getValue().getStatus()).isEqualTo(TeamPackageStatus.COMPLETED);
    }

    @Test
    void aClosedAssignmentCannotChange() {
        TeamPackageAssignment closed = assignment();
        closed.setStatus(TeamPackageStatus.COMPLETED);
        when(assignmentRepository.findByIdForUpdate(assignmentId)).thenReturn(Optional.of(closed));

        TeamPackageAssignmentDTO dto = request(1);
        dto.setStatus(TeamPackageStatus.CANCELLED);
        assertThatThrownBy(() -> service.updateStatus(assignmentId, dto))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("open assignment");
    }

    private TeamPackageAssignmentDTO request(int count) {
        TeamPackageAssignmentDTO dto = new TeamPackageAssignmentDTO();
        dto.setAidPackageId(packageId.toString());
        dto.setRescueTeamId(teamId.toString());
        dto.setPackageCount(count);
        return dto;
    }

    private RescueTeam team() {
        RescueTeam team = new RescueTeam();
        team.setId(teamId);
        team.setTeamName("Colombo medical");
        team.setOrganization("DMC");
        team.setPhone("0771234567");
        team.setTeamType(TeamType.MEDICAL);
        team.setAvailable(true);
        team.setCapacity(4);
        return team;
    }

    private AidPackage pack() {
        AidPackage aidPackage = new AidPackage();
        aidPackage.setId(packageId);
        aidPackage.setName("Water pack");
        aidPackage.setType(AidPackageType.WATER);
        aidPackage.setDescription("Drinking water");
        return aidPackage;
    }

    private TeamPackageAssignment assignment() {
        TeamPackageAssignment assignment = new TeamPackageAssignment();
        assignment.setId(assignmentId);
        assignment.setAidPackage(pack());
        assignment.setRescueTeam(team());
        assignment.setPackageCount(1);
        assignment.setStatus(TeamPackageStatus.ASSIGNED);
        return assignment;
    }
}
