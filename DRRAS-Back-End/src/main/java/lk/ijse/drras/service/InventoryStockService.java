package lk.ijse.drras.service;

import lk.ijse.drras.dto.ReservationRequestDTO;
import lk.ijse.drras.dto.ResourceMovementDTO;
import lk.ijse.drras.dto.ResourceReservationDTO;
import lk.ijse.drras.dto.StockReconciliationDTO;
import lk.ijse.drras.dto.StockTransferDTO;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface InventoryStockService {

    ResourceReservationDTO reserve(UUID inventoryId, ReservationRequestDTO request);

    ResourceReservationDTO allocate(UUID reservationId);

    void settleReservation(UUID reservationId, int delivered, int returned, int writtenOff);

    void settleReservation(
            UUID reservationId,
            int delivered,
            int returned,
            int writtenOff,
            String writeOffReason
    );

    ResourceReservationDTO cancel(UUID reservationId);

    ResourceReservationDTO getReservation(UUID reservationId);

    List<ResourceMovementDTO> getMovements(UUID inventoryId);

    PageResponse<ResourceMovementDTO> pageMovements(UUID inventoryId, Pageable pageable);

    void receive(UUID inventoryId, int quantity);

    StockTransferDTO transfer(UUID sourceInventoryId, UUID destinationInventoryId, int quantity, String reason);

    List<ResourceMovementDTO> getTransfer(UUID transferId);

    ResourceMovementDTO returnDelivered(UUID reservationId, int quantity, String reason);

    StockReconciliationDTO reconcile(UUID inventoryId);
}
