package lk.ijse.drras.controller.aid;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.aid.aidpackage.*;
import lk.ijse.drras.service.aid.AidPackageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aid-packages")
@RequiredArgsConstructor
public class AidPackageController {

    private final AidPackageService service;


    //Create aid package
    @PostMapping
    public AidPackageResponseDTO create(
            @Valid @RequestBody AidPackageCreateDTO dto
    ){
        return service.create(dto);
    }


    //Update aid package
    @PutMapping("/{id}")
    public AidPackageResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody AidPackageUpdateDTO dto
    ){
        return service.update(id,dto);
    }


    //Get aid package by ID
    @GetMapping("/{id}")
    public AidPackageResponseDTO getById(
            @PathVariable String id
    ){
        return service.getById(id);
    }


    //Get all aid packages
    @GetMapping
    public List<AidPackageResponseDTO> getAll(){
        return service.getAll();
    }


    //Delete aid package
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ){
        service.delete(id);
    }
}