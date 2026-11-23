package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.RescueTeamDTO;
import lk.ijse.drras.entity.RescueTeam;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.RescueTeamRepository;
import lk.ijse.drras.service.RescueTeamService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RescueTeamServiceImpl implements RescueTeamService {

    private final RescueTeamRepository rescueTeamRepository;
    private final ModelMapper modelMapper;

    @Override
    public void saveRescueTeam(RescueTeamDTO dto) {

        RescueTeam rescueTeam = modelMapper.map(dto, RescueTeam.class);

        //Generate ID
        String lastId = rescueTeamRepository.findAll()
                .stream()
                .map(RescueTeam::getId)
                .sorted()
                .reduce((first, second) -> second)
                .orElse(null);

        if (lastId == null) {
            rescueTeam.setId("RST0001");
        } else {
            int lastNumber = Integer.parseInt(lastId.substring(3));
            rescueTeam.setId(String.format("RST%04d", lastNumber + 1));
        }

        rescueTeamRepository.save(rescueTeam);
    }

    @Override
    public void updateRescueTeam(String id, RescueTeamDTO dto) {

        RescueTeam rescueTeam = rescueTeamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));

        rescueTeam.setTeamName(dto.getTeamName());
        rescueTeam.setOrganization(dto.getOrganization());
        rescueTeam.setPhone(dto.getPhone());
        rescueTeam.setTeamType(dto.getTeamType());

        rescueTeamRepository.save(rescueTeam);
    }

    @Override
    public void deleteRescueTeam(String id) {

        rescueTeamRepository.deleteById(id);
    }

    @Override
    public RescueTeamDTO getSelectedRescueTeam(String id) {

        RescueTeam rescueTeam = rescueTeamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue Team Not Found"));

        return modelMapper.map(rescueTeam, RescueTeamDTO.class);
    }

    @Override
    public List<RescueTeamDTO> getAllRescueTeams() {

        return rescueTeamRepository.findAll()
                .stream()
                .map(rescueTeam -> modelMapper.map(rescueTeam, RescueTeamDTO.class))
                .toList();
    }
}