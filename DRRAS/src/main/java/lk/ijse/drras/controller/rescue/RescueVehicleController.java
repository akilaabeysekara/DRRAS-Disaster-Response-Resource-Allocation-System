package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.rescue.rescuevehicle.*;
import lk.ijse.drras.service.rescue.RescueVehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rescue-vehicles")
@RequiredArgsConstructor
public class RescueVehicleController {

    private final RescueVehicleService service;

    //Create vehicle
    @PostMapping
    public RescueVehicleResponseDTO createVehicle(
            @Valid @RequestBody RescueVehicleCreateDTO dto
    ){
        return service.createVehicle(dto);
    }

    //Update vehicle
    @PutMapping("/{id}")
    public RescueVehicleResponseDTO updateVehicle(
            @PathVariable String id,
            @Valid @RequestBody RescueVehicleUpdateDTO dto
    ){
        return service.updateVehicle(id, dto);
    }

    //Get vehicle by id
    @GetMapping("/{id}")
    public RescueVehicleResponseDTO getVehicle(
            @PathVariable String id
    ){
        return service.getVehicleById(id);
    }

    //Get all vehicles
    @GetMapping
    public List<RescueVehicleResponseDTO> getAllVehicles(){
        return service.getAllVehicles();
    }

    //Delete vehicle
    @DeleteMapping("/{id}")
    public void deleteVehicle(
            @PathVariable String id
    ){
        service.deleteVehicle(id);
    }
}