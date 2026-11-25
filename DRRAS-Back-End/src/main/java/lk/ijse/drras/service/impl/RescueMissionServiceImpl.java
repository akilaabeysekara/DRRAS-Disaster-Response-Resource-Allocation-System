package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.RescueMissionDTO;
import lk.ijse.drras.entity.RescueMission;
import lk.ijse.drras.entity.RescueTeam;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.RescueMissionRepository;
import lk.ijse.drras.repository.RescueTeamRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.RescueMissionService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RescueMissionServiceImpl implements RescueMissionService {

    private final RescueMissionRepository rescueMissionRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final ModelMapper modelMapper;

    @Override
    public void saveRescueMission(RescueMissionDTO dto) {

        RescueMission rescueMission = modelMapper.map(dto, RescueMission.class);


        RescueTeam rescueTeam = rescueTeamRepository.findById(UUID.fromString(dto.getRescueTeamId()))
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));

        VictimRequest victimRequest = victimRequestRepository.findById(UUID.fromString(dto.getVictimRequestId()))
                .orElseThrow(() -> new ResourceNotFoundException("Victim Request Not Found"));

        rescueMission.setRescueTeam(rescueTeam);
        rescueMission.setVictimRequest(victimRequest);

        rescueMissionRepository.save(rescueMission);
    }

    @Override
    public void updateRescueMission(UUID id, RescueMissionDTO dto) {

        RescueMission rescueMission = rescueMissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        rescueMission.setStatus(dto.getStatus());
        rescueMission.setNotes(dto.getNotes());

        RescueTeam rescueTeam = rescueTeamRepository.findById(UUID.fromString(dto.getRescueTeamId()))
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));

        VictimRequest victimRequest = victimRequestRepository.findById(UUID.fromString(dto.getVictimRequestId()))
                .orElseThrow(() -> new ResourceNotFoundException("Victim Request Not Found"));

        rescueMission.setRescueTeam(rescueTeam);
        rescueMission.setVictimRequest(victimRequest);

        rescueMissionRepository.save(rescueMission);
    }

    @Override
    public void deleteRescueMission(UUID id) {

        rescueMissionRepository.deleteById(id);
    }

    @Override
    public RescueMissionDTO getSelectedRescueMission(UUID id) {

        RescueMission rescueMission = rescueMissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        RescueMissionDTO dto = modelMapper.map(rescueMission, RescueMissionDTO.class);

        dto.setRescueTeamId(rescueMission.getRescueTeam().getId().toString());
        dto.setVictimRequestId(rescueMission.getVictimRequest().getId().toString());

        return dto;
    }

    @Override
    public List<RescueMissionDTO> getAllRescueMissions() {

        return rescueMissionRepository.findAll().stream().map(rescueMission -> {

            RescueMissionDTO dto = modelMapper.map(rescueMission, RescueMissionDTO.class);

            dto.setRescueTeamId(rescueMission.getRescueTeam().getId().toString());
            dto.setVictimRequestId(rescueMission.getVictimRequest().getId().toString());

            return dto;

        }).toList();
    }
}