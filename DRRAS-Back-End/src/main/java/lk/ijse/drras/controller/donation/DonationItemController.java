package lk.ijse.drras.controller.donation;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.donation.DonationItemDTO;
import lk.ijse.drras.service.donation.DonationItemService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import lk.ijse.drras.util.SortFields;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/donation-items")
@RequiredArgsConstructor
public class DonationItemController {

    private final DonationItemService donationItemService;

    //Create
    @PostMapping
    public ResponseEntity<APIResponse<DonationItemDTO>> create(@Valid @RequestBody DonationItemDTO dto) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation item created successfully",
                        donationItemService.createDonationItem(dto)
                )
        );
    }

    //Update
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<DonationItemDTO>> update(
            @PathVariable UUID id,
            @Valid @RequestBody DonationItemDTO dto) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation item updated successfully",
                        donationItemService.updateDonationItem(id, dto)
                )
        );
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<DonationItemDTO>> getById(@PathVariable UUID id) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation item retrieved successfully",
                        donationItemService.getDonationItemById(id)
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<?>> getAll(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Donation items retrieved successfully",
                Pages.list(page, size, sort, SortFields.DONATION_ITEM, SortFields.ID,
                        donationItemService::getAllDonationItems,
                        donationItemService::pageDonationItems)
        ));
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> delete(@PathVariable UUID id) {

        donationItemService.deleteDonationItem(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation item deleted successfully",
                        null
                )
        );
    }
}