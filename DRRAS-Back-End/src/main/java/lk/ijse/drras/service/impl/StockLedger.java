package lk.ijse.drras.service.impl;

import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.ResourceMovement;
import lk.ijse.drras.entity.ResourceReservation;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.MovementType;
import lk.ijse.drras.repository.ResourceMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class StockLedger {

    private final ResourceMovementRepository resourceMovementRepository;

    void record(
            Inventory inventory,
            ResourceReservation reservation,
            VictimRequest victimRequest,
            MovementType movementType,
            int quantity
    ) {
        ResourceMovement movement = new ResourceMovement();
        movement.setInventory(inventory);
        movement.setReservation(reservation);
        movement.setVictimRequest(victimRequest);
        movement.setMovementType(movementType);
        movement.setQuantity(quantity);
        movement.setQuantityAvailableAfter(inventory.getQuantityAvailable());
        movement.setQuantityReservedAfter(inventory.getQuantityReserved());
        resourceMovementRepository.save(movement);
    }
}
