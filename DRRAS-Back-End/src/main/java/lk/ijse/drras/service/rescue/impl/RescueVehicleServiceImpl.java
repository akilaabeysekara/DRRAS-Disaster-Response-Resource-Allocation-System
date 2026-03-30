package lk.ijse.drras.service.rescue.impl;

import lk.ijse.drras.dto.rescue.rescuevehicle.*;
import lk.ijse.drras.entity.rescue.RescueVehicle;
import lk.ijse.drras.mapper.rescue.RescueVehicleMapper;
import lk.ijse.drras.repository.rescue.RescueVehicleRepository;
import lk.ijse.drras.service.rescue.RescueVehicleService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RescueVehicleServiceImpl implements RescueVehicleService {

    private final RescueVehicleRepository repository;
    private final RescueVehicleMapper mapper;
    private final IdGenerator idGenerator;

    //Create new vehicle
    @Override
    public RescueVehicleResponseDTO createVehicle(RescueVehicleCreateDTO dto) {

        //Check duplicate registration number
        if (repository.existsByRegistrationNumber(dto.getRegistrationNumber())) {
            throw new RuntimeException("Vehicle with this registration already exists");
        }

        RescueVehicle vehicle = mapper.toEntity(dto);

        //Generate vehicle id
        vehicle.setId(idGenerator.generate("rescue_vehicle","RVH"));

        RescueVehicle saved = repository.save(vehicle);

        return mapper.toResponseDTO(saved);
    }

    //Update vehicle
    @Override
    public RescueVehicleResponseDTO updateVehicle(String id, RescueVehicleUpdateDTO dto) {

        //Find vehicle
        RescueVehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        //Update fields
        mapper.updateEntity(dto, vehicle);

        RescueVehicle updated = repository.save(vehicle);

        return mapper.toResponseDTO(updated);
    }

    //Get vehicle by id
    @Override
    public RescueVehicleResponseDTO getVehicleById(String id) {

        RescueVehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        return mapper.toResponseDTO(vehicle);
    }

    //Get all vehicles
    @Override
    public List<RescueVehicleResponseDTO> getAllVehicles() {

        List<RescueVehicle> vehicles = repository.findAll();

        return mapper.toResponseDTOList(vehicles);
    }

    //Delete vehicle
    @Override
    public void deleteVehicle(String id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException("Vehicle not found");
        }

        repository.deleteById(id);
    }
}