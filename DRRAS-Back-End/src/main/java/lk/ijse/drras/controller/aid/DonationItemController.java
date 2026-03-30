package lk.ijse.drras.controller.aid;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.aid.donationitem.*;
import lk.ijse.drras.service.aid.DonationItemService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donation-items")
@RequiredArgsConstructor
public class DonationItemController {

    private final DonationItemService donationItemService;

    //Create donation item
    @PostMapping
    public DonationItemResponseDTO create(
            @Valid @RequestBody DonationItemCreateDTO dto
    ){
        return donationItemService.create(dto);
    }

    //Update donation item
    @PutMapping("/{id}")
    public DonationItemResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody DonationItemUpdateDTO dto
    ){
        return donationItemService.update(id, dto);
    }

    //Delete donation item
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        donationItemService.delete(id);
    }

    //Get by id
    @GetMapping("/{id}")
    public DonationItemResponseDTO getById(@PathVariable String id){
        return donationItemService.getById(id);
    }

    //Get all
    @GetMapping
    public List<DonationItemResponseDTO> getAll(){
        return donationItemService.getAll();
    }

    //Get by donation
    @GetMapping("/donation/{donationId}")
    public List<DonationItemResponseDTO> getByDonation(
            @PathVariable String donationId
    ){
        return donationItemService.getByDonation(donationId);
    }
}