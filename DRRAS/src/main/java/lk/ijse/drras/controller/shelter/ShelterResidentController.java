package lk.ijse.drras.controller.shelter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.shelter.shelterresident.*;
import lk.ijse.drras.service.shelter.ShelterResidentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/shelter-residents")
@RequiredArgsConstructor
public class ShelterResidentController {

    private final ShelterResidentService service;

    //Create resident check-in
    @PostMapping
    public ShelterResidentResponseDTO create(
            @Valid @RequestBody ShelterResidentCreateDTO dto
    ) {
        return service.createShelterResident(dto);
    }

    //Update checkout
    @PutMapping
    public ShelterResidentResponseDTO update(
            @Valid @RequestBody ShelterResidentUpdateDTO dto
    ) {
        return service.updateShelterResident(dto);
    }

    //Get resident by ID
    @GetMapping("/{id}")
    public ShelterResidentResponseDTO getById(
            @PathVariable String id
    ) {
        return service.getShelterResidentById(id);
    }

    //Get all residents
    @GetMapping
    public List<ShelterResidentResponseDTO> getAll() {
        return service.getAllShelterResidents();
    }

    //Delete resident
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        service.deleteShelterResident(id);
    }

}