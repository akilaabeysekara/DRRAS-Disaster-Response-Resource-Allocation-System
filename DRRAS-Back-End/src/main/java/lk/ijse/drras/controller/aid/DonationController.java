package lk.ijse.drras.controller.aid;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.aid.donation.*;
import lk.ijse.drras.service.aid.DonationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donations")
@RequiredArgsConstructor
public class DonationController {

    private final DonationService donationService;


    //Create donation
    @PostMapping
    public DonationResponseDTO createDonation(@Valid @RequestBody DonationCreateDTO dto) {
        return donationService.createDonation(dto);
    }


    //Update donation
    @PutMapping
    public DonationResponseDTO updateDonation(@Valid @RequestBody DonationUpdateDTO dto) {
        return donationService.updateDonation(dto);
    }


    //Get donation by id
    @GetMapping("/{id}")
    public DonationResponseDTO getDonation(@PathVariable String id) {
        return donationService.getDonation(id);
    }


    //Get all donations
    @GetMapping
    public List<DonationResponseDTO> getAllDonations() {
        return donationService.getAllDonations();
    }


    //Delete donation
    @DeleteMapping("/{id}")
    public void deleteDonation(@PathVariable String id) {
        donationService.deleteDonation(id);
    }
}