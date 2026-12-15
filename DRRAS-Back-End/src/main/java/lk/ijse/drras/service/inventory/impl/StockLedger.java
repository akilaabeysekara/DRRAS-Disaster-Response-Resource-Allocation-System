package lk.ijse.drras.service.inventory.impl;

import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.inventory.ResourceMovement;
import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.inventory.MovementType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.inventory.ResourceMovementRepository;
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
