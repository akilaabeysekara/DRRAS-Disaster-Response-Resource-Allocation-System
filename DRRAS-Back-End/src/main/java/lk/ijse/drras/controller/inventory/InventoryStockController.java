package lk.ijse.drras.controller.inventory;
import lk.ijse.drras.controller.Pages;


import jakarta.validation.Valid;
import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.dto.inventory.ReservationRequestDTO;
import lk.ijse.drras.dto.inventory.ResourceMovementDTO;
import lk.ijse.drras.dto.inventory.ResourceReservationDTO;
import lk.ijse.drras.dto.inventory.StockAdjustmentDTO;
import lk.ijse.drras.dto.inventory.StockReceiptDTO;
import lk.ijse.drras.dto.inventory.StockReconciliationDTO;
import lk.ijse.drras.dto.inventory.StockReturnRequestDTO;
import lk.ijse.drras.dto.inventory.StockTransferDTO;
import lk.ijse.drras.dto.inventory.StockTransferRequestDTO;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.util.APIResponse;
import lk.ijse.drras.util.SortFields;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public ResponseEntity<APIResponse<?>> getMovements(
            @PathVariable UUID inventoryId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Stock movements retrieved successfully",
                        Pages.list(page, size, sort, SortFields.MOVEMENT, SortFields.CREATED,
                                () -> inventoryStockService.getMovements(inventoryId),
                                pageable -> inventoryStockService.pageMovements(inventoryId, pageable))
                )
        );
    }

    @PostMapping("/transfers")
    public ResponseEntity<APIResponse<StockTransferDTO>> transfer(@Valid @RequestBody StockTransferRequestDTO request) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Stock transferred successfully",
                inventoryStockService.transfer(
                        request.getSourceInventoryId(),
                        request.getDestinationInventoryId(),
                        request.getQuantity(),
                        request.getReason())
        ));
    }

    @GetMapping("/transfers/{transferId}")
    public ResponseEntity<APIResponse<List<ResourceMovementDTO>>> getTransfer(@PathVariable UUID transferId) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Stock transfer retrieved successfully",
                inventoryStockService.getTransfer(transferId)
        ));
    }

    @PostMapping("/reservations/{reservationId}/returns")
    public ResponseEntity<APIResponse<ResourceMovementDTO>> returnDelivered(
            @PathVariable UUID reservationId,
            @Valid @RequestBody StockReturnRequestDTO request) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Delivered stock returned successfully",
                inventoryStockService.returnDelivered(reservationId, request.getQuantity(), request.getReason())
        ));
    }

    @PostMapping("/{inventoryId}/adjustments")
    public ResponseEntity<APIResponse<InventoryDTO>> adjust(
            @PathVariable UUID inventoryId,
            @Valid @RequestBody StockAdjustmentDTO request) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Stock adjusted successfully",
                inventoryService.adjust(inventoryId, request.getQuantityOnHand(), request.getReason())
        ));
    }

    @GetMapping("/{inventoryId}/reconciliation")
    public ResponseEntity<APIResponse<StockReconciliationDTO>> reconcile(@PathVariable UUID inventoryId) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Stock reconciliation retrieved successfully",
                inventoryStockService.reconcile(inventoryId)
        ));
    }
}
