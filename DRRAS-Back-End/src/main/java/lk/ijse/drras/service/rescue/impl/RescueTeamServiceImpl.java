package lk.ijse.drras.service.rescue.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.rescueteam.*;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.mapper.rescue.RescueTeamMapper;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.service.rescue.RescueTeamService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RescueTeamServiceImpl implements RescueTeamService {

    private final RescueTeamRepository rescueTeamRepository;
    private final RescueTeamMapper rescueTeamMapper;
    private final IdGenerator idGenerator;


    //Create rescue team
    @Override
    public RescueTeamResponseDTO createRescueTeam(RescueTeamCreateDTO dto) {

        RescueTeam team = rescueTeamMapper.toEntity(dto);

        //Generate id
        team.setId(idGenerator.generate("rescue_team","RST"));

        RescueTeam saved = rescueTeamRepository.save(team);

        return rescueTeamMapper.toResponse(saved);
    }


    //Update rescue team
    @Override
    public RescueTeamResponseDTO updateRescueTeam(String id, RescueTeamUpdateDTO dto) {

        RescueTeam team = rescueTeamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rescue team not found"));

        //Update entity fields
        rescueTeamMapper.updateEntity(team, dto);

        RescueTeam updated = rescueTeamRepository.save(team);

        return rescueTeamMapper.toResponse(updated);
    }


    //Get rescue team by id
    @Override
    public RescueTeamResponseDTO getRescueTeam(String id) {

        RescueTeam team = rescueTeamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rescue team not found"));

        return rescueTeamMapper.toResponse(team);
    }


    //Get all rescue teams
    @Override
    public List<RescueTeamResponseDTO> getAllRescueTeams() {

        List<RescueTeam> teams = rescueTeamRepository.findAll();

        return rescueTeamMapper.toResponseList(teams);
    }


    //Delete rescue team
    @Override
    public void deleteRescueTeam(String id) {

        if (!rescueTeamRepository.existsById(id)) {
            throw new RuntimeException("Rescue team not found");
        }

        rescueTeamRepository.deleteById(id);
    }


    //Internal DTO for service usage
    @Override
    public RescueTeamInternalDTO getInternalTeam(String id) {

        RescueTeam team = rescueTeamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rescue team not found"));

        return rescueTeamMapper.toDTO(team);
    }

}