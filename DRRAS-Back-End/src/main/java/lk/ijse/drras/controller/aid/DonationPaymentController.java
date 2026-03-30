package lk.ijse.drras.controller.aid;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.aid.donationpayment.*;
import lk.ijse.drras.service.aid.DonationPaymentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donation-payments")
@RequiredArgsConstructor
public class DonationPaymentController {

    private final DonationPaymentService donationPaymentService;

    //Create donation payment
    @PostMapping
    public DonationPaymentResponseDTO create(
            @Valid @RequestBody DonationPaymentCreateDTO dto
    ) {
        return donationPaymentService.create(dto);
    }

    //Get payment by id
    @GetMapping("/{id}")
    public DonationPaymentResponseDTO getById(
            @PathVariable String id
    ) {
        return donationPaymentService.getById(id);
    }

    //Get all payments
    @GetMapping
    public List<DonationPaymentResponseDTO> getAll() {
        return donationPaymentService.getAll();
    }

    //Update payment
    @PutMapping("/{id}")
    public DonationPaymentResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody DonationPaymentUpdateDTO dto
    ) {
        return donationPaymentService.update(id, dto);
    }

    //Delete payment
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        donationPaymentService.delete(id);
    }
}