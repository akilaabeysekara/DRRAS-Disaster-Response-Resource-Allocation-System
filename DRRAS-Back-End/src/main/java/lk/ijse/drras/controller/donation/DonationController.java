package lk.ijse.drras.controller.donation;
import lk.ijse.drras.controller.Pages;
import lk.ijse.drras.controller.StaffView;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.donation.DonationDTO;
import lk.ijse.drras.dto.donation.PublicDonationDTO;
import lk.ijse.drras.dto.donation.DonationEventDTO;
import lk.ijse.drras.service.donation.DonationService;
import lk.ijse.drras.util.APIResponse;
import lk.ijse.drras.util.SortFields;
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

    @PostMapping("/{id}/verify")
    public ResponseEntity<APIResponse<DonationDTO>> verifyDonation(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Donation verified successfully",
                donationService.verifyDonation(id)
        ));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<APIResponse<DonationDTO>> rejectDonation(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Donation rejected successfully",
                donationService.rejectDonation(id)
        ));
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<APIResponse<List<DonationEventDTO>>> getHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Donation history retrieved successfully",
                donationService.getDonationHistory(id)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<?>> getDonationById(@PathVariable UUID id) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation retrieved successfully",
                        StaffView.one(donationService.getDonationById(id), PublicDonationDTO::from)
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<?>> getAllDonations(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donations retrieved successfully",
                        StaffView.redact(Pages.list(page, size, sort, SortFields.DONATION, SortFields.ID,
                                donationService::getAllDonations,
                                donationService::pageDonations), PublicDonationDTO::from)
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