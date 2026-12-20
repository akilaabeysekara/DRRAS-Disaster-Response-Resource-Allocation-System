package lk.ijse.drras.controller.donation;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.donation.AcceptedCardDTO;
import lk.ijse.drras.dto.donation.CardPaymentStatus;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.dto.donation.PayHereCheckoutRequest;
import lk.ijse.drras.dto.donation.PayHereCheckoutResponse;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import lk.ijse.drras.util.SortFields;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/donation-payments")
@RequiredArgsConstructor
public class DonationPaymentController {

    private final DonationPaymentService paymentService;

    @PostMapping("/card")
    public ResponseEntity<APIResponse<PayHereCheckoutResponse>> startCardCheckout(
            @Valid @RequestBody PayHereCheckoutRequest request) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "PayHere checkout started",
                paymentService.startCardCheckout(request)
        ));
    }

    @GetMapping("/card/{orderId}")
    public ResponseEntity<APIResponse<CardPaymentStatus>> cardPayment(@PathVariable String orderId) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Card payment status retrieved",
                paymentService.cardPaymentStatus(orderId)
        ));
    }

    /**
     * PayHere server notification. Public because PayHere has no DRRAS login.
     * The checksum is checked before any payment row changes.
     */
    @PostMapping(value = "/payhere/notify", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<Void> payHereNotify(@RequestParam Map<String, String> form) {
        paymentService.applyPayHereNotification(form);
        return ResponseEntity.ok().build();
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