package lk.ijse.drras.service.impl;

import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.ResourceMovement;
import lk.ijse.drras.entity.ResourceReservation;
import lk.ijse.drras.entity.User;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.MovementType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.ResourceMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class StockLedger {

    private final ResourceMovementRepository resourceMovementRepository;

    ResourceMovement record(
            Inventory inventory,
            ResourceReservation reservation,
            VictimRequest victimRequest,
            MovementType movementType,
            int quantity,
            User actor,
            String reason,
            UUID transferId
    ) {
        if (actor == null || actor.getId() == null) {
            throw new CustomException("Authenticated staff user is required");
        }
        ResourceMovement movement = new ResourceMovement();
        movement.setInventory(inventory);
        movement.setReservation(reservation);
        movement.setVictimRequest(victimRequest);
        movement.setMovementType(movementType);
        movement.setQuantity(quantity);
        movement.setQuantityAvailableAfter(inventory.getQuantityAvailable());
        movement.setQuantityReservedAfter(inventory.getQuantityReserved());
        movement.setActor(actor);
        movement.setReason(requiredReason(reason));
        movement.setTransferId(transferId);
        resourceMovementRepository.save(movement);
        return movement;
    }

    static String requiredReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CustomException("A reason is required");
        }
        String trimmed = reason.trim();
        if (trimmed.length() > 500) {
            throw new CustomException("Reason cannot exceed 500 characters");
        }
        return trimmed;
    }
}
