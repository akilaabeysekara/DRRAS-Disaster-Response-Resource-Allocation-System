package lk.ijse.drras.controller.donation;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.donation.AcceptedCardDTO;
import lk.ijse.drras.dto.donation.CardDonationReceipt;
import lk.ijse.drras.dto.donation.CardDonationRequest;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.SortFields;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/donation-payments")
@RequiredArgsConstructor
public class DonationPaymentController {

    private final DonationPaymentService paymentService;

    @PostMapping("/card")
    public ResponseEntity<APIResponse<CardDonationReceipt>> chargeCard(
            @Valid @RequestBody CardDonationRequest request) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Card donation accepted",
                paymentService.chargeCard(request)
        ));
    }

    @GetMapping("/accepted-cards")
    public ResponseEntity<APIResponse<List<AcceptedCardDTO>>> acceptedCards() {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Accepted cards retrieved successfully",
                paymentService.acceptedCards()
        ));
    }

    //Create
    @PostMapping
    public ResponseEntity<APIResponse<DonationPaymentDTO>> createPayment(
            @Valid @RequestBody DonationPaymentDTO dto) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Payment created successfully",
                        paymentService.createPayment(dto)
                )
        );
    }

    //Update
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<DonationPaymentDTO>> updatePayment(
            @PathVariable UUID id,
            @Valid @RequestBody DonationPaymentDTO dto) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Payment updated successfully",
                        paymentService.updatePayment(id, dto)
                )
        );
    }

    //Get by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<DonationPaymentDTO>> getPayment(@PathVariable UUID id) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Payment retrieved successfully",
                        paymentService.getPaymentById(id)
                )
        );
    }

    //Get all
    @GetMapping
    public ResponseEntity<APIResponse<?>> getAllPayments(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Payments retrieved successfully",
                Pages.list(page, size, sort, SortFields.DONATION_PAYMENT, SortFields.ID,
                        paymentService::getAllPayments,
                        paymentService::pagePayments)
        ));
    }

    //Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deletePayment(@PathVariable UUID id) {

        paymentService.deletePayment(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Payment deleted successfully",
                        null
                )
        );
    }
}