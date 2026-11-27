package lk.ijse.drras.service;

import lk.ijse.drras.dto.ReservationRequestDTO;
import lk.ijse.drras.dto.ResourceMovementDTO;
import lk.ijse.drras.dto.ResourceReservationDTO;

import java.util.List;
import java.util.UUID;

public interface InventoryStockService {

    ResourceReservationDTO reserve(UUID inventoryId, ReservationRequestDTO request);

    ResourceReservationDTO allocate(UUID reservationId);

    void settleReservation(UUID reservationId, int delivered, int returned, int writtenOff);

    ResourceReservationDTO cancel(UUID reservationId);

    ResourceReservationDTO getReservation(UUID reservationId);

    List<ResourceMovementDTO> getMovements(UUID inventoryId);

    void receive(UUID inventoryId, int quantity);
}
