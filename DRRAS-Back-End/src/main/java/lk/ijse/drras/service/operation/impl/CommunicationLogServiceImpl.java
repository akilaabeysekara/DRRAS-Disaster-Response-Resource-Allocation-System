package lk.ijse.drras.service.operation.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.operation.communicationlog.*;
import lk.ijse.drras.entity.operation.CommunicationLog;
import lk.ijse.drras.entity.operation.IncidentCommand;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.mapper.operation.CommunicationLogMapper;
import lk.ijse.drras.repository.operation.CommunicationLogRepository;
import lk.ijse.drras.repository.operation.IncidentCommandRepository;
import lk.ijse.drras.repository.operation.OperationTaskRepository;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.service.operation.CommunicationLogService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommunicationLogServiceImpl implements CommunicationLogService {

    private final CommunicationLogRepository repository;
    private final CommunicationLogMapper mapper;
    private final IdGenerator idGenerator;

    private final RescueTeamRepository rescueTeamRepository;
    private final IncidentCommandRepository incidentCommandRepository;
    private final OperationTaskRepository operationTaskRepository;
    private final RescueMissionRepository rescueMissionRepository;

    //Create communication log
    @Override
    public CommunicationLogResponseDTO createCommunicationLog(CommunicationLogCreateDTO dto) {

        //Convert DTO to entity
        CommunicationLog entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("communication_log","COM"));

        //Find sender team
        RescueTeam senderTeam = rescueTeamRepository.findById(dto.getSenderTeamId())
                .orElseThrow(() -> new RuntimeException("Sender team not found"));

        entity.setSenderTeam(senderTeam);

        //Find incident command
        if(dto.getIncidentCommandId() != null){
            IncidentCommand command = incidentCommandRepository.findById(dto.getIncidentCommandId())
                    .orElseThrow(() -> new RuntimeException("Incident command not found"));

            entity.setIncidentCommand(command);
        }

        //Find operation task
        if(dto.getOperationTaskId() != null){
            OperationTask task = operationTaskRepository.findById(dto.getOperationTaskId())
                    .orElseThrow(() -> new RuntimeException("Operation task not found"));

            entity.setOperationTask(task);
        }

        //Find rescue mission
        if(dto.getRescueMissionId() != null){
            RescueMission mission = rescueMissionRepository.findById(dto.getRescueMissionId())
                    .orElseThrow(() -> new RuntimeException("Rescue mission not found"));

            entity.setRescueMission(mission);
        }

        //Save entity
        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }


    //Update communication log
    @Override
    public CommunicationLogResponseDTO updateCommunicationLog(String id, CommunicationLogUpdateDTO dto) {

        //Find existing record
        CommunicationLog entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Communication log not found"));

        //Update basic fields
        mapper.updateEntity(dto, entity);

        //Update sender team
        if(dto.getSenderTeamId() != null){
            RescueTeam team = rescueTeamRepository.findById(dto.getSenderTeamId())
                    .orElseThrow(() -> new RuntimeException("Sender team not found"));

            entity.setSenderTeam(team);
        }

        //Update incident command
        if(dto.getIncidentCommandId() != null){
            IncidentCommand command = incidentCommandRepository.findById(dto.getIncidentCommandId())
                    .orElseThrow(() -> new RuntimeException("Incident command not found"));

            entity.setIncidentCommand(command);
        }

        //Update operation task
        if(dto.getOperationTaskId() != null){
            OperationTask task = operationTaskRepository.findById(dto.getOperationTaskId())
                    .orElseThrow(() -> new RuntimeException("Operation task not found"));

            entity.setOperationTask(task);
        }

        //Update rescue mission
        if(dto.getRescueMissionId() != null){
            RescueMission mission = rescueMissionRepository.findById(dto.getRescueMissionId())
                    .orElseThrow(() -> new RuntimeException("Rescue mission not found"));

            entity.setRescueMission(mission);
        }

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }


    //Get communication log by id
    @Override
    public CommunicationLogResponseDTO getCommunicationLogById(String id) {

        CommunicationLog entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Communication log not found"));

        return mapper.toResponseDTO(entity);
    }


    //Get all communication logs
    @Override
    public List<CommunicationLogResponseDTO> getAllCommunicationLogs() {

        return mapper.toResponseDTOList(repository.findAll());
    }


    //Delete communication log
    @Override
    public void deleteCommunicationLog(String id) {

        CommunicationLog entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Communication log not found"));

        repository.delete(entity);
    }

}