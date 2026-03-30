package lk.ijse.drras.service.operation.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskCreateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskUpdateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskResponseDTO;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.operation.IncidentCommand;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.mapper.operation.OperationTaskMapper;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.repository.operation.IncidentCommandRepository;
import lk.ijse.drras.repository.operation.OperationTaskRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.service.operation.OperationTaskService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OperationTaskServiceImpl implements OperationTaskService {

    private final OperationTaskRepository repository;
    private final IncidentCommandRepository incidentCommandRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final DisasterZoneRepository disasterZoneRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final OperationTaskMapper mapper;
    private final IdGenerator idGenerator;

    //Create operation task
    @Override
    public OperationTaskResponseDTO createOperationTask(OperationTaskCreateDTO dto) {

        //Convert DTO to entity
        OperationTask task = mapper.toEntity(dto);

        //Generate ID
        task.setId(idGenerator.generate("operation_task", "OPT"));

        //Validate incident command
        IncidentCommand command = incidentCommandRepository.findById(dto.getIncidentCommandId())
                .orElseThrow(() -> new RuntimeException("Incident Command not found"));
        task.setIncidentCommand(command);

        //Validate assigned team
        if (dto.getAssignedTeamId() != null) {
            RescueTeam team = rescueTeamRepository.findById(dto.getAssignedTeamId())
                    .orElseThrow(() -> new RuntimeException("Rescue Team not found"));
            task.setAssignedTeam(team);
        }

        //Validate disaster zone
        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = disasterZoneRepository.findById(dto.getDisasterZoneId())
                    .orElseThrow(() -> new RuntimeException("Disaster Zone not found"));
            task.setDisasterZone(zone);
        }

        //Validate location
        if (dto.getLocationId() != null) {
            GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
            task.setLocation(location);
        }

        //Save task
        OperationTask savedTask = repository.save(task);

        return mapper.toResponse(savedTask);
    }


    //Update operation task
    @Override
    public OperationTaskResponseDTO updateOperationTask(OperationTaskUpdateDTO dto) {

        //Find existing task
        OperationTask task = repository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Operation task not found"));

        //Update fields
        mapper.updateEntity(task, dto);

        //Validate team
        if (dto.getAssignedTeamId() != null) {
            RescueTeam team = rescueTeamRepository.findById(dto.getAssignedTeamId())
                    .orElseThrow(() -> new RuntimeException("Rescue Team not found"));
            task.setAssignedTeam(team);
        }

        //Validate disaster zone
        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = disasterZoneRepository.findById(dto.getDisasterZoneId())
                    .orElseThrow(() -> new RuntimeException("Disaster Zone not found"));
            task.setDisasterZone(zone);
        }

        //Validate location
        if (dto.getLocationId() != null) {
            GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
            task.setLocation(location);
        }

        OperationTask updatedTask = repository.save(task);

        return mapper.toResponse(updatedTask);
    }


    //Get task by id
    @Override
    public OperationTaskResponseDTO getOperationTaskById(String id) {

        OperationTask task = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Operation task not found"));

        return mapper.toResponse(task);
    }


    //Get all tasks
    @Override
    public List<OperationTaskResponseDTO> getAllOperationTasks() {

        List<OperationTask> tasks = repository.findAll();

        return mapper.toResponseList(tasks);
    }


    //Delete task
    @Override
    public void deleteOperationTask(String id) {

        OperationTask task = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Operation task not found"));

        repository.delete(task);
    }
}