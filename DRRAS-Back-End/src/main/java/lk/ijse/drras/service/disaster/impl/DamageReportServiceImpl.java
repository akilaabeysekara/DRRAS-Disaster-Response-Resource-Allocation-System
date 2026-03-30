package lk.ijse.drras.service.disaster.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.damagereport.*;
import lk.ijse.drras.entity.disaster.*;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.mapper.disaster.DamageReportMapper;
import lk.ijse.drras.repository.disaster.*;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.repository.operation.OperationTaskRepository;
import lk.ijse.drras.repository.rescue.RescueTeamRepository;
import lk.ijse.drras.service.disaster.DamageReportService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DamageReportServiceImpl implements DamageReportService {

    private final DamageReportRepository repository;
    private final DisasterEventRepository disasterEventRepository;
    private final DisasterZoneRepository disasterZoneRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final OperationTaskRepository operationTaskRepository;

    private final DamageReportMapper mapper;
    private final IdGenerator idGenerator;

    //Create damage report
    @Override
    public DamageReportResponseDTO createDamageReport(DamageReportCreateDTO dto) {

        //Map DTO -> Entity
        DamageReport entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("damage_report", "DMG"));

        //Validate disaster event
        DisasterEvent event = disasterEventRepository.findById(dto.getDisasterEventId())
                .orElseThrow(() -> new RuntimeException("Disaster event not found"));
        entity.setDisasterEvent(event);

        //Optional disaster zone
        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = disasterZoneRepository.findById(dto.getDisasterZoneId())
                    .orElseThrow(() -> new RuntimeException("Disaster zone not found"));
            entity.setDisasterZone(zone);
        }

        //Optional location
        if (dto.getLocationId() != null) {
            GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
            entity.setLocation(location);
        }

        //Validate rescue team
        RescueTeam team = rescueTeamRepository.findById(dto.getReportedById())
                .orElseThrow(() -> new RuntimeException("Rescue team not found"));
        entity.setReportedBy(team);

        //Optional operation task
        if (dto.getOperationTaskId() != null) {
            OperationTask task = operationTaskRepository.findById(dto.getOperationTaskId())
                    .orElseThrow(() -> new RuntimeException("Operation task not found"));
            entity.setOperationTask(task);
        }

        //Save entity
        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Update damage report
    @Override
    public DamageReportResponseDTO updateDamageReport(String id, DamageReportUpdateDTO dto) {

        //Find existing report
        DamageReport entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Damage report not found"));

        //Update simple fields
        mapper.updateEntity(dto, entity);

        //Update disaster event
        if (dto.getDisasterEventId() != null) {
            DisasterEvent event = disasterEventRepository.findById(dto.getDisasterEventId())
                    .orElseThrow(() -> new RuntimeException("Disaster event not found"));
            entity.setDisasterEvent(event);
        }

        //Update zone
        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = disasterZoneRepository.findById(dto.getDisasterZoneId())
                    .orElseThrow(() -> new RuntimeException("Disaster zone not found"));
            entity.setDisasterZone(zone);
        }

        //Update location
        if (dto.getLocationId() != null) {
            GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
            entity.setLocation(location);
        }

        //Update rescue team
        if (dto.getReportedById() != null) {
            RescueTeam team = rescueTeamRepository.findById(dto.getReportedById())
                    .orElseThrow(() -> new RuntimeException("Rescue team not found"));
            entity.setReportedBy(team);
        }

        //Update task
        if (dto.getOperationTaskId() != null) {
            OperationTask task = operationTaskRepository.findById(dto.getOperationTaskId())
                    .orElseThrow(() -> new RuntimeException("Operation task not found"));
            entity.setOperationTask(task);
        }

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Get single report
    @Override
    public DamageReportResponseDTO getDamageReport(String id) {

        DamageReport entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Damage report not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all reports
    @Override
    public List<DamageReportResponseDTO> getAllDamageReports() {

        List<DamageReport> list = repository.findAll();

        return mapper.toResponseDTOList(list);
    }

    //Delete report
    @Override
    public void deleteDamageReport(String id) {

        DamageReport entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Damage report not found"));

        repository.delete(entity);
    }
}