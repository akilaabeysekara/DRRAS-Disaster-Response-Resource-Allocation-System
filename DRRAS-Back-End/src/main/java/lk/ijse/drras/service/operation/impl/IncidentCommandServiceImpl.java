package lk.ijse.drras.service.operation.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.operation.incidentcommand.*;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.operation.IncidentCommand;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.mapper.operation.IncidentCommandMapper;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.operation.IncidentCommandRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.service.operation.IncidentCommandService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentCommandServiceImpl implements IncidentCommandService {

    private final IncidentCommandRepository repository;
    private final DisasterEventRepository disasterEventRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final IncidentCommandMapper mapper;
    private final IdGenerator idGenerator;


    //Create incident command
    @Override
    public IncidentCommandResponseDTO createIncidentCommand(IncidentCommandCreateDTO dto) {

        //Validate disaster event
        DisasterEvent event = disasterEventRepository.findById(dto.getDisasterEventId())
                .orElseThrow(() -> new RuntimeException("Disaster event not found"));

        //Validate rescue team
        RescueTeam team = rescueTeamRepository.findById(dto.getLeadTeamId())
                .orElseThrow(() -> new RuntimeException("Rescue team not found"));

        //Map dto -> entity
        IncidentCommand command = mapper.toEntity(dto);

        //Generate ID
        command.setId(idGenerator.generate("incident_command", "CMD"));

        //Set validated references
        command.setDisasterEvent(event);
        command.setLeadTeam(team);

        //Save
        IncidentCommand saved = repository.save(command);

        //Return response
        return mapper.toResponse(saved);
    }


    //Update incident command
    @Override
    public IncidentCommandResponseDTO updateIncidentCommand(IncidentCommandUpdateDTO dto) {

        IncidentCommand command = repository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Incident command not found"));

        //Validate disaster event
        DisasterEvent event = disasterEventRepository.findById(dto.getDisasterEventId())
                .orElseThrow(() -> new RuntimeException("Disaster event not found"));

        //Validate rescue team
        RescueTeam team = rescueTeamRepository.findById(dto.getLeadTeamId())
                .orElseThrow(() -> new RuntimeException("Rescue team not found"));

        //Update fields
        mapper.updateEntity(command, dto);

        command.setDisasterEvent(event);
        command.setLeadTeam(team);

        //Save update
        IncidentCommand updated = repository.save(command);

        return mapper.toResponse(updated);
    }


    //Get incident command by id
    @Override
    public IncidentCommandResponseDTO getIncidentCommandById(String id) {

        IncidentCommand command = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident command not found"));

        return mapper.toResponse(command);
    }


    //Get all incident commands
    @Override
    public List<IncidentCommandResponseDTO> getAllIncidentCommands() {

        List<IncidentCommand> list = repository.findAll();

        return mapper.toResponseList(list);
    }


    //Delete incident command
    @Override
    public void deleteIncidentCommand(String id) {

        IncidentCommand command = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident command not found"));

        repository.delete(command);
    }
}