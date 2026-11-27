package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.ReservationRequestDTO;
import lk.ijse.drras.dto.ResourceMovementDTO;
import lk.ijse.drras.dto.ResourceReservationDTO;
import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.ResourceMovement;
import lk.ijse.drras.entity.ResourceReservation;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.MovementType;
import lk.ijse.drras.enums.ReservationStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.InventoryRepository;
import lk.ijse.drras.repository.ResourceMovementRepository;
import lk.ijse.drras.repository.ResourceReservationRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.InventoryStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryStockServiceImpl implements InventoryStockService {

    private final InventoryRepository inventoryRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final ResourceReservationRepository resourceReservationRepository;
    private final ResourceMovementRepository resourceMovementRepository;
    private final StockLedger stockLedger;

    // Hold free stock for an open victim request. On-hand quantity stays unchanged.
    @Override
    @Transactional
    public ResourceReservationDTO reserve(UUID inventoryId, ReservationRequestDTO request) {
        int quantity = requireQuantity(request);
        UUID victimRequestId = UUID.fromString(request.getVictimRequestId());

        // Inventory is locked before the request so every stock writer uses the same first lock.
        Inventory inventory = lockedInventory(inventoryId);
        VictimRequest victimRequest = victimRequestRepository.findByIdForUpdate(victimRequestId)
                .orElseThrow(() -> new CustomException("Victim request not found"));

        if (victimRequest.getStatus() == null || !victimRequest.getStatus().isOpen()) {
            throw new CustomException("Resources can only be reserved for an open victim request");
        }
        if (quantity > freeStock(inventory)) {
            throw new CustomException("Insufficient stock");
        }

        inventory.setQuantityReserved(reserved(inventory) + quantity);
        inventoryRepository.save(inventory);

        ResourceReservation reservation = new ResourceReservation();
        reservation.setInventory(inventory);
        reservation.setVictimRequest(victimRequest);
        reservation.setQuantity(quantity);
        reservation.setStatus(ReservationStatus.ACTIVE);
        ResourceReservation saved = resourceReservationRepository.save(reservation);

        stockLedger.record(inventory, saved, victimRequest, MovementType.RESERVE, quantity);
        return toReservationDto(saved, inventory);
    }

    // Consume a held reservation. This is the verified allocation; the request stays open.
    @Override
    @Transactional
    public ResourceReservationDTO allocate(UUID reservationId) {
        LockedReservation locked = lockedReservation(reservationId);
        ResourceReservation reservation = locked.reservation();
        Inventory inventory = locked.inventory();

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new CustomException("Only an active reservation can be allocated");
        }

        int quantity = reservation.getQuantity();
        if (reserved(inventory) < quantity || inventory.getQuantityAvailable() < quantity) {
            throw new CustomException("Insufficient stock");
        }

        inventory.setQuantityReserved(reserved(inventory) - quantity);
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() - quantity);
        reservation.setStatus(ReservationStatus.ALLOCATED);
        inventoryRepository.save(inventory);
        resourceReservationRepository.save(reservation);

        stockLedger.record(inventory, reservation, reservation.getVictimRequest(), MovementType.ALLOCATE, quantity);
        return toReservationDto(reservation, inventory);
    }

    // Release held stock. Allocated stock has already been consumed and stays consumed.
    @Override
    @Transactional
    public ResourceReservationDTO cancel(UUID reservationId) {
        LockedReservation locked = lockedReservation(reservationId);
        ResourceReservation reservation = locked.reservation();
        Inventory inventory = locked.inventory();

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new CustomException("Only an active reservation can be cancelled");
        }

        int quantity = reservation.getQuantity();
        if (reserved(inventory) < quantity) {
            throw new CustomException("Reserved stock is inconsistent");
        }

        inventory.setQuantityReserved(reserved(inventory) - quantity);
        reservation.setStatus(ReservationStatus.CANCELLED);
        inventoryRepository.save(inventory);
        resourceReservationRepository.save(reservation);

        stockLedger.record(inventory, reservation, reservation.getVictimRequest(), MovementType.RELEASE, quantity);
        return toReservationDto(reservation, inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public ResourceReservationDTO getReservation(UUID reservationId) {
        ResourceReservation reservation = resourceReservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return toReservationDto(reservation, reservation.getInventory());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResourceMovementDTO> getMovements(UUID inventoryId) {
        if (!inventoryRepository.existsById(inventoryId)) {
            throw new ResourceNotFoundException("Inventory not found");
        }
        return resourceMovementRepository.findByInventory_IdOrderByCreatedAtAscIdAsc(inventoryId)
                .stream()
                .map(this::toMovementDto)
                .toList();
    }

    @Override
    @Transactional
    public void receive(UUID inventoryId, int quantity) {
        if (quantity <= 0) {
            throw new CustomException("Receipt quantity must be positive");
        }
        Inventory inventory = lockedInventory(inventoryId);
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() + quantity);
        inventoryRepository.save(inventory);
        stockLedger.record(inventory, null, null, MovementType.RECEIPT, quantity);
    }

    private LockedReservation lockedReservation(UUID reservationId) {
        UUID inventoryId = resourceReservationRepository.findInventoryIdById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        Inventory inventory = lockedInventory(inventoryId);
        ResourceReservation reservation = resourceReservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return new LockedReservation(inventory, reservation);
    }

    private Inventory lockedInventory(UUID inventoryId) {
        return inventoryRepository.findByIdForUpdate(inventoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
    }

    private static int requireQuantity(ReservationRequestDTO request) {
        if (request == null || request.getVictimRequestId() == null || request.getVictimRequestId().isBlank()) {
            throw new CustomException("Victim request ID is required");
        }
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new CustomException("Reservation quantity must be positive");
        }
        return request.getQuantity();
    }

    private static int freeStock(Inventory inventory) {
        return inventory.getQuantityAvailable() - reserved(inventory);
    }

    private static int reserved(Inventory inventory) {
        return inventory.getQuantityReserved() == null ? 0 : inventory.getQuantityReserved();
    }

    private ResourceReservationDTO toReservationDto(ResourceReservation reservation, Inventory inventory) {
        ResourceReservationDTO dto = new ResourceReservationDTO();
        dto.setId(reservation.getId().toString());
        dto.setQuantity(reservation.getQuantity());
        dto.setStatus(reservation.getStatus());
        dto.setInventoryId(inventory.getId().toString());
        dto.setVictimRequestId(reservation.getVictimRequest().getId().toString());
        dto.setQuantityAvailable(inventory.getQuantityAvailable());
        dto.setQuantityReserved(reserved(inventory));
        return dto;
    }

    private ResourceMovementDTO toMovementDto(ResourceMovement movement) {
        ResourceMovementDTO dto = new ResourceMovementDTO();
        dto.setId(movement.getId().toString());
        dto.setMovementType(movement.getMovementType());
        dto.setQuantity(movement.getQuantity());
        dto.setQuantityAvailableAfter(movement.getQuantityAvailableAfter());
        dto.setQuantityReservedAfter(movement.getQuantityReservedAfter());
        dto.setInventoryId(movement.getInventory().getId().toString());
        dto.setVictimRequestId(movement.getVictimRequest() == null ? null : movement.getVictimRequest().getId().toString());
        dto.setReservationId(movement.getReservation() == null ? null : movement.getReservation().getId().toString());
        dto.setCreatedAt(movement.getCreatedAt());
        return dto;
    }

    private record LockedReservation(Inventory inventory, ResourceReservation reservation) {
    }
}
