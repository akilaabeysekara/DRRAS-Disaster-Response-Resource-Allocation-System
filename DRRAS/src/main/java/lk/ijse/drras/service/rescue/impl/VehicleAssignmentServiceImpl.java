package lk.ijse.drras.service.rescue.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.vehicleassignment.*;
import lk.ijse.drras.entity.rescue.VehicleAssignment;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueVehicle;
import lk.ijse.drras.mapper.rescue.VehicleAssignmentMapper;
import lk.ijse.drras.repository.rescue.VehicleAssignmentRepository;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.rescue.RescueVehicleRepository;
import lk.ijse.drras.service.rescue.VehicleAssignmentService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleAssignmentServiceImpl implements VehicleAssignmentService {

    private final VehicleAssignmentRepository repository;
    private final RescueMissionRepository missionRepository;
    private final RescueVehicleRepository vehicleRepository;
    private final VehicleAssignmentMapper mapper;
    private final IdGenerator idGenerator;

    //Create assignment
    @Override
    public VehicleAssignmentResponseDTO create(VehicleAssignmentCreateDTO dto) {

        VehicleAssignment entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("vehicle_assignment","VAS"));

        //Find mission
        RescueMission mission = missionRepository.findById(dto.getMissionId())
                .orElseThrow(() -> new RuntimeException("Mission not found"));

        //Find vehicle
        RescueVehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        entity.setMission(mission);
        entity.setVehicle(vehicle);

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Update assignment
    @Override
    public VehicleAssignmentResponseDTO update(String id, VehicleAssignmentUpdateDTO dto) {

        VehicleAssignment entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        mapper.updateEntity(dto, entity);

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Get by id
    @Override
    public VehicleAssignmentResponseDTO getById(String id) {

        VehicleAssignment entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all assignments
    @Override
    public List<VehicleAssignmentResponseDTO> getAll() {

        List<VehicleAssignment> list = repository.findAll();

        return mapper.toResponseDTOList(list);
    }

    //Delete assignment
    @Override
    public void delete(String id) {

        VehicleAssignment entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        repository.delete(entity);
    }

    //Internal usage
    @Override
    public VehicleAssignmentInternalDTO getInternal(String id) {

        VehicleAssignment entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        return mapper.toInternalDTO(entity);
    }
}