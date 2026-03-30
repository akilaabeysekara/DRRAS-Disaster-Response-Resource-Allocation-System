package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.rescuevehicle.*;

import java.util.List;

public interface RescueVehicleService {

    //Create new rescue vehicle
    RescueVehicleResponseDTO createVehicle(RescueVehicleCreateDTO dto);

    //Update vehicle details
    RescueVehicleResponseDTO updateVehicle(String id, RescueVehicleUpdateDTO dto);

    //Get vehicle by id
    RescueVehicleResponseDTO getVehicleById(String id);

    //Get all vehicles
    List<RescueVehicleResponseDTO> getAllVehicles();

    //Delete vehicle
    void deleteVehicle(String id);

}