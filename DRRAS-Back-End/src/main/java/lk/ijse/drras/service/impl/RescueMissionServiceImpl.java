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

        //Generate ID
        String lastId = rescueMissionRepository.findAll()
                .stream()
                .map(RescueMission::getId)
                .sorted()
                .reduce((first, second) -> second)
                .orElse(null);

        if (lastId == null) {
            rescueMission.setId("RMS0001");
        } else {
            int lastNumber = Integer.parseInt(lastId.substring(3));
            rescueMission.setId(String.format("RMS%04d", lastNumber + 1));
        }

        RescueTeam rescueTeam = rescueTeamRepository.findById(dto.getRescueTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));

        VictimRequest victimRequest = victimRequestRepository.findById(dto.getVictimRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Victim Request Not Found"));

        rescueMission.setRescueTeam(rescueTeam);
        rescueMission.setVictimRequest(victimRequest);

        rescueMissionRepository.save(rescueMission);
    }

    @Override
    public void updateRescueMission(String id, RescueMissionDTO dto) {

        RescueMission rescueMission = rescueMissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        rescueMission.setStatus(dto.getStatus());
        rescueMission.setNotes(dto.getNotes());

        RescueTeam rescueTeam = rescueTeamRepository.findById(dto.getRescueTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));

        VictimRequest victimRequest = victimRequestRepository.findById(dto.getVictimRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Victim Request Not Found"));

        rescueMission.setRescueTeam(rescueTeam);
        rescueMission.setVictimRequest(victimRequest);

        rescueMissionRepository.save(rescueMission);
    }

    @Override
    public void deleteRescueMission(String id) {

        rescueMissionRepository.deleteById(id);
    }

    @Override
    public RescueMissionDTO getSelectedRescueMission(String id) {

        RescueMission rescueMission = rescueMissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Mission Not Found"));

        RescueMissionDTO dto = modelMapper.map(rescueMission, RescueMissionDTO.class);

        dto.setRescueTeamId(rescueMission.getRescueTeam().getId());
        dto.setVictimRequestId(rescueMission.getVictimRequest().getId());

        return dto;
    }

    @Override
    public List<RescueMissionDTO> getAllRescueMissions() {

        return rescueMissionRepository.findAll().stream().map(rescueMission -> {

            RescueMissionDTO dto = modelMapper.map(rescueMission, RescueMissionDTO.class);

            dto.setRescueTeamId(rescueMission.getRescueTeam().getId());
            dto.setVictimRequestId(rescueMission.getVictimRequest().getId());

            return dto;

        }).toList();
    }
}