package lk.ijse.drras.controller.shelter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.shelter.shelter.ShelterCreateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterUpdateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterResponseDTO;
import lk.ijse.drras.service.shelter.ShelterService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/shelters")
@RequiredArgsConstructor
public class ShelterController {

    private final ShelterService shelterService;

    //Create shelter
    @PostMapping
    public ShelterResponseDTO create(
            @Valid @RequestBody ShelterCreateDTO dto
    ){
        return shelterService.createShelter(dto);
    }

    //Update shelter
    @PutMapping
    public ShelterResponseDTO update(
            @Valid @RequestBody ShelterUpdateDTO dto
    ){
        return shelterService.updateShelter(dto);
    }

    //Get shelter by id
    @GetMapping("/{id}")
    public ShelterResponseDTO getById(
            @PathVariable String id
    ){
        return shelterService.getShelter(id);
    }

    //Get all shelters
    @GetMapping
    public List<ShelterResponseDTO> getAll(){
        return shelterService.getAllShelters();
    }

    //Delete shelter
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ){
        shelterService.deleteShelter(id);
    }
}