package lk.ijse.drras.service.rescue.impl;

import lk.ijse.drras.dto.rescue.TeamPackageAssignmentDTO;
import lk.ijse.drras.entity.distribution.AidPackage;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.rescue.TeamPackageAssignment;
import lk.ijse.drras.enums.rescue.TeamPackageStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.distribution.AidPackageItemRepository;
import lk.ijse.drras.repository.distribution.AidPackageRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.repository.rescue.TeamPackageAssignmentRepository;
import lk.ijse.drras.service.rescue.TeamPackageAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamPackageAssignmentServiceImpl implements TeamPackageAssignmentService {

    private final TeamPackageAssignmentRepository assignmentRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final AidPackageRepository aidPackageRepository;
    private final AidPackageItemRepository aidPackageItemRepository;

    @Override
    @Transactional
    public TeamPackageAssignmentDTO assign(TeamPackageAssignmentDTO dto) {
        UUID teamId = parseId(dto.getRescueTeamId(), "Rescue team ID is required");
        UUID packageId = parseId(dto.getAidPackageId(), "Aid package ID is required");
        if (dto.getPackageCount() == null || dto.getPackageCount() <= 0) {
            throw new CustomException("Package count must be positive");
        }

        RescueTeam team = rescueTeamRepository.findByIdForUpdate(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue team not found"));
        AidPackage aidPackage = aidPackageRepository.findById(packageId)
                .orElseThrow(() -> new ResourceNotFoundException("Aid package not found"));
        if (!Boolean.TRUE.equals(team.getAvailable())) {
            throw new CustomException("Rescue team is not available");
        }
        if (aidPackageItemRepository.findByAidPackage_Id(packageId).isEmpty()) {
            throw new CustomException("Aid package has no resources. Add contents before assigning it to a team.");
        }
        if (assignmentRepository.existsByRescueTeam_IdAndStatus(teamId, TeamPackageStatus.ASSIGNED)) {
            throw new CustomException("Rescue team already carries an aid package. Complete or cancel that assignment first.");
        }

        TeamPackageAssignment assignment = new TeamPackageAssignment();
        assignment.setRescueTeam(team);
        assignment.setAidPackage(aidPackage);
        assignment.setPackageCount(dto.getPackageCount());
        assignment.setNotes(blankToNull(dto.getNotes()));
        assignment.setStatus(TeamPackageStatus.ASSIGNED);
        return toDto(assignmentRepository.save(assignment));
    }

    @Override
    @Transactional
    public TeamPackageAssignmentDTO updateStatus(UUID id, TeamPackageAssignmentDTO dto) {
        TeamPackageAssignment assignment = assignmentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team package assignment not found"));
        if (dto.getStatus() == null) {
            throw new CustomException("Assignment status is required");
        }
        if (dto.getRescueTeamId() != null && !dto.getRescueTeamId().equals(assignment.getRescueTeam().getId().toString())) {
            throw new CustomException("Assigned rescue team cannot be changed");
        }
        if (dto.getAidPackageId() != null && !dto.getAidPackageId().equals(assignment.getAidPackage().getId().toString())) {
            throw new CustomException("Assigned aid package cannot be changed");
        }
        if (dto.getPackageCount() != null && !dto.getPackageCount().equals(assignment.getPackageCount())) {
            throw new CustomException("Assigned package count cannot be changed");
        }
        if (assignment.getStatus() != TeamPackageStatus.ASSIGNED) {
            throw new CustomException("Only an open assignment can be completed or cancelled");
        }
        if (dto.getStatus() == TeamPackageStatus.ASSIGNED) {
            return toDto(assignment);
        }
        if (dto.getStatus() != TeamPackageStatus.COMPLETED && dto.getStatus() != TeamPackageStatus.CANCELLED) {
            throw new CustomException("Assignment can only be completed or cancelled");
        }
        assignment.setStatus(dto.getStatus());
        return toDto(assignmentRepository.save(assignment));
    }

    @Override
    @Transactional(readOnly = true)
    public TeamPackageAssignmentDTO getById(UUID id) {
        return toDto(assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team package assignment not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamPackageAssignmentDTO> getAll() {
        return assignmentRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        TeamPackageAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team package assignment not found"));
        if (assignment.getStatus() != TeamPackageStatus.ASSIGNED) {
            throw new CustomException("Completed or cancelled assignments stay on record");
        }
        assignmentRepository.delete(assignment);
    }

    private TeamPackageAssignmentDTO toDto(TeamPackageAssignment assignment) {
        TeamPackageAssignmentDTO dto = new TeamPackageAssignmentDTO();
        dto.setId(assignment.getId().toString());
        dto.setPackageCount(assignment.getPackageCount());
        dto.setStatus(assignment.getStatus());
        dto.setNotes(assignment.getNotes());
        dto.setAidPackageId(assignment.getAidPackage().getId().toString());
        dto.setPackageName(assignment.getAidPackage().getName());
        dto.setPackageType(assignment.getAidPackage().getType() == null ? null : assignment.getAidPackage().getType().name());
        dto.setPackageDescription(assignment.getAidPackage().getDescription());
        dto.setRescueTeamId(assignment.getRescueTeam().getId().toString());
        dto.setTeamName(assignment.getRescueTeam().getTeamName());
        dto.setOrganization(assignment.getRescueTeam().getOrganization());
        dto.setPhone(assignment.getRescueTeam().getPhone());
        dto.setTeamType(assignment.getRescueTeam().getTeamType() == null ? null : assignment.getRescueTeam().getTeamType().name());
        dto.setCapacity(assignment.getRescueTeam().getCapacity());
        dto.setCreatedAt(assignment.getCreatedAt());
        dto.setUpdatedAt(assignment.getUpdatedAt());
        return dto;
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static UUID parseId(String rawId, String message) {
        if (rawId == null || rawId.isBlank()) {
            throw new CustomException(message);
        }
        try {
            return UUID.fromString(rawId);
        } catch (IllegalArgumentException exception) {
            throw new CustomException(message);
        }
    }
}
