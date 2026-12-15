package lk.ijse.drras.controller.donation;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.donation.DonorDTO;
import lk.ijse.drras.service.donation.DonorService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import lk.ijse.drras.util.SortFields;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/donors")
@RequiredArgsConstructor
public class DonorController {

    private final DonorService donorService;

    //Create donor
    @PostMapping
    public ResponseEntity<APIResponse<DonorDTO>> createDonor(@Valid @RequestBody DonorDTO dto) {

        DonorDTO createdDonor = donorService.createDonor(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donor created successfully",
                        createdDonor
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<APIResponse<DonorDTO>> currentDonor() {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Donor retrieved successfully",
                donorService.currentDonor()
        ));
    }

    //Update donor
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<DonorDTO>> updateDonor(
            @PathVariable UUID id,
            @Valid @RequestBody DonorDTO dto) {

        DonorDTO updatedDonor = donorService.updateDonor(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donor updated successfully",
                        updatedDonor
                )
        );
    }

    //Get donor by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<DonorDTO>> getDonorById(@PathVariable UUID id) {

        DonorDTO donor = donorService.getDonorById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donor retrieved successfully",
                        donor
                )
        );
    }

    //Get all donors
    @GetMapping
    public ResponseEntity<APIResponse<?>> getAllDonors(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Donors retrieved successfully",
                Pages.list(page, size, sort, SortFields.DONOR, SortFields.ID,
                        donorService::getAllDonors,
                        donorService::pageDonors)
        ));
    }

    //Delete donor
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteDonor(@PathVariable UUID id) {

        donorService.deleteDonor(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donor deleted successfully",
                        null
                )
        );
    }
}