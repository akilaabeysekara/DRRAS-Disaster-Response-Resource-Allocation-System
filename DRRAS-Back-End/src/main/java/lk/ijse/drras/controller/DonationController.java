package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.DonationDTO;
import lk.ijse.drras.service.DonationService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/donations")
@RequiredArgsConstructor
public class DonationController {

    private final DonationService donationService;

    //Create donation
    @PostMapping
    public ResponseEntity<APIResponse<DonationDTO>> createDonation(@Valid @RequestBody DonationDTO dto) {

        DonationDTO created = donationService.createDonation(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation created successfully",
                        created
                )
        );
    }

    //Update donation
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<DonationDTO>> updateDonation(
            @PathVariable UUID id,
            @Valid @RequestBody DonationDTO dto) {

        DonationDTO updated = donationService.updateDonation(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation updated successfully",
                        updated
                )
        );
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<DonationDTO>> getDonationById(@PathVariable UUID id) {

        DonationDTO donation = donationService.getDonationById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation retrieved successfully",
                        donation
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<List<DonationDTO>>> getAllDonations() {

        List<DonationDTO> donations = donationService.getAllDonations();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donations retrieved successfully",
                        donations
                )
        );
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteDonation(@PathVariable UUID id) {

        donationService.deleteDonation(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation deleted successfully",
                        null
                )
        );
    }
}