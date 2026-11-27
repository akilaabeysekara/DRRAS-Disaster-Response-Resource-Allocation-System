package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.InventoryDTO;
import lk.ijse.drras.dto.ReservationRequestDTO;
import lk.ijse.drras.dto.ResourceMovementDTO;
import lk.ijse.drras.dto.ResourceReservationDTO;
import lk.ijse.drras.dto.StockReceiptDTO;
import lk.ijse.drras.service.InventoryService;
import lk.ijse.drras.service.InventoryStockService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryStockController {

    private final InventoryStockService inventoryStockService;
    private final InventoryService inventoryService;

    @PostMapping("/{inventoryId}/receipts")
    public ResponseEntity<APIResponse<InventoryDTO>> receive(
            @PathVariable UUID inventoryId,
            @Valid @RequestBody StockReceiptDTO request) {

        inventoryStockService.receive(inventoryId, request.getQuantity());

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Stock received successfully",
                        inventoryService.getInventoryById(inventoryId)
                )
        );
    }

    @PostMapping("/{inventoryId}/reservations")
    public ResponseEntity<APIResponse<ResourceReservationDTO>> reserve(
            @PathVariable UUID inventoryId,
            @Valid @RequestBody ReservationRequestDTO request) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Stock reserved successfully",
                        inventoryStockService.reserve(inventoryId, request)
                )
        );
    }

    @PostMapping("/reservations/{reservationId}/allocate")
    public ResponseEntity<APIResponse<ResourceReservationDTO>> allocate(@PathVariable UUID reservationId) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Stock allocated successfully",
                        inventoryStockService.allocate(reservationId)
                )
        );
    }

    @PostMapping("/reservations/{reservationId}/cancel")
    public ResponseEntity<APIResponse<ResourceReservationDTO>> cancel(@PathVariable UUID reservationId) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Reservation cancelled successfully",
                        inventoryStockService.cancel(reservationId)
                )
        );
    }

    @GetMapping("/reservations/{reservationId}")
    public ResponseEntity<APIResponse<ResourceReservationDTO>> getReservation(@PathVariable UUID reservationId) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Reservation retrieved successfully",
                        inventoryStockService.getReservation(reservationId)
                )
        );
    }

    @GetMapping("/{inventoryId}/movements")
    public ResponseEntity<APIResponse<List<ResourceMovementDTO>>> getMovements(@PathVariable UUID inventoryId) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Stock movements retrieved successfully",
                        inventoryStockService.getMovements(inventoryId)
                )
        );
    }
}
