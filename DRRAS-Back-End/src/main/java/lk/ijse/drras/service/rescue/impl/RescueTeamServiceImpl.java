package lk.ijse.drras.service.rescue.impl;

import lk.ijse.drras.dto.rescue.RescueTeamDTO;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.service.rescue.RescueTeamService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RescueTeamServiceImpl implements RescueTeamService {

    private static final List<RescueStatus> ACTIVE = List.of(RescueStatus.PENDING, RescueStatus.IN_PROGRESS);

    private final RescueTeamRepository rescueTeamRepository;
    private final RescueMissionRepository rescueMissionRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public void saveRescueTeam(RescueTeamDTO dto) {
        RescueTeam rescueTeam = modelMapper.map(dto, RescueTeam.class);
        rescueTeam.setCapacity(requireCapacity(dto.getCapacity()));
        rescueTeam.setAvailable(dto.getAvailable() == null || dto.getAvailable());
        rescueTeamRepository.save(rescueTeam);
    }

    @Override
    @Transactional
    public void updateRescueTeam(UUID id, RescueTeamDTO dto) {
        RescueTeam rescueTeam = rescueTeamRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));

        if (dto.getTeamName() != null) {
            rescueTeam.setTeamName(dto.getTeamName());
        }
        if (dto.getOrganization() != null) {
            rescueTeam.setOrganization(dto.getOrganization());
        }
        if (dto.getPhone() != null) {
            rescueTeam.setPhone(dto.getPhone());
        }
        if (dto.getTeamType() != null) {
            rescueTeam.setTeamType(dto.getTeamType());
        }
        if (dto.getCapacity() != null) {
            rescueTeam.setCapacity(requireCapacity(dto.getCapacity()));
        }
        if (dto.getAvailable() != null) {
            rescueTeam.setAvailable(dto.getAvailable());
        }

        List<RescueMission> activeMissions = rescueMissionRepository.findByRescueTeam_IdAndStatusIn(id, ACTIVE);
        if (!activeMissions.isEmpty()) {
            if (!Boolean.TRUE.equals(rescueTeam.getAvailable())) {
                throw new CustomException("Rescue team cannot be taken off duty during an active mission");
            }
            int required = activeMissions.stream()
                    .map(RescueMission::getVictimRequest)
                    .map(VictimRequest::getNumberOfPeople)
                    .filter(people -> people != null)
                    .mapToInt(Integer::intValue)
                    .max()
                    .orElse(1);
            if (rescueTeam.getCapacity() < required) {
                throw new CustomException("Rescue team capacity cannot fall below the active mission");
            }
        }

        rescueTeamRepository.save(rescueTeam);
    }

    @Override
    @Transactional
    public void deleteRescueTeam(UUID id) {
        if (!rescueTeamRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rescue Team Not Found");
        }
        if (rescueMissionRepository.existsByRescueTeam_Id(id)) {
            throw new CustomException("Rescue team with mission history cannot be deleted");
        }
        rescueTeamRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RescueTeamDTO getSelectedRescueTeam(UUID id) {
        RescueTeam rescueTeam = rescueTeamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));
        return toDto(rescueTeam);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RescueTeamDTO> getAllRescueTeams() {
        return rescueTeamRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RescueTeamDTO> getAvailableTeamsForRequest(UUID victimRequestId) {
        VictimRequest request = victimRequestRepository.findById(victimRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Victim Request Not Found"));
        if (request.getStatus() == null || !request.getStatus().isOpen()) {
            throw new CustomException("Rescue teams can only be assigned to an open victim request");
        }
        if (request.getNumberOfPeople() == null || request.getNumberOfPeople() <= 0) {
            throw new CustomException("Number of people must be positive");
        }
        return rescueTeamRepository.findAvailableForAssignment(
                        request.getNumberOfPeople(),
                        TeamAssignmentPolicy.suitableTypes(request.getAssistanceType()),
                        ACTIVE)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private RescueTeamDTO toDto(RescueTeam team) {
        RescueTeamDTO dto = modelMapper.map(team, RescueTeamDTO.class);
        dto.setId(team.getId().toString());
        return dto;
    }

    private static int requireCapacity(Integer capacity) {
        if (capacity == null || capacity <= 0) {
            throw new CustomException("Team capacity must be positive");
        }
        return capacity;
    }
}
