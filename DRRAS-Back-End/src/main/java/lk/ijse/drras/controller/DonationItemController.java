package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.DonationItemDTO;
import lk.ijse.drras.service.DonationItemService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donation-items")
@CrossOrigin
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
            @PathVariable String id,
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
    public ResponseEntity<APIResponse<DonationItemDTO>> getById(@PathVariable String id) {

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
    public ResponseEntity<APIResponse<List<DonationItemDTO>>> getAll() {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Donation items retrieved successfully",
                        donationItemService.getAllDonationItems()
                )
        );
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> delete(@PathVariable String id) {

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