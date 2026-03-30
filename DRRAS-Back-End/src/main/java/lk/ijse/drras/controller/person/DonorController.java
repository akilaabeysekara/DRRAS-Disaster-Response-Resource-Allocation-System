package lk.ijse.drras.controller.person;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.person.donor.*;
import lk.ijse.drras.service.person.DonorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donors")
@RequiredArgsConstructor
public class DonorController {

    private final DonorService donorService;


    //Create donor
    @PostMapping
    public DonorResponseDTO createDonor(@Valid @RequestBody DonorCreateDTO dto) {
        return donorService.createDonor(dto);
    }


    //Update donor
    @PutMapping("/{id}")
    public DonorResponseDTO updateDonor(
            @PathVariable String id,
            @RequestBody DonorUpdateDTO dto
    ) {
        return donorService.updateDonor(id, dto);
    }


    //Get donor by id
    @GetMapping("/{id}")
    public DonorResponseDTO getDonor(@PathVariable String id) {
        return donorService.getDonor(id);
    }


    //Get all donors
    @GetMapping
    public List<DonorResponseDTO> getAllDonors() {
        return donorService.getAllDonors();
    }


    //Delete donor
    @DeleteMapping("/{id}")
    public void deleteDonor(@PathVariable String id) {
        donorService.deleteDonor(id);
    }

}