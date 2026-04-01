package lk.ijse.drras.controller.disaster;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.disaster.disasterzone.*;
import lk.ijse.drras.service.disaster.DisasterZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/disaster-zones")
@RequiredArgsConstructor
public class DisasterZoneController {

    private final DisasterZoneService service;

    //Create zone
    @PostMapping
    public DisasterZoneResponseDTO create(
            @Valid @RequestBody DisasterZoneCreateDTO dto
    ){
        return service.create(dto);
    }

    //Update zone
    @PutMapping("/{id}")
    public DisasterZoneResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody DisasterZoneUpdateDTO dto
    ){
        return service.update(id,dto);
    }

    //Get zone by id
    @GetMapping("/{id}")
    public DisasterZoneResponseDTO getById(@PathVariable String id){
        return service.getById(id);
    }

    //Get all zones
    @GetMapping
    public List<DisasterZoneResponseDTO> getAll(){
        return service.getAll();
    }

    //Delete zone
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        service.delete(id);
    }

}