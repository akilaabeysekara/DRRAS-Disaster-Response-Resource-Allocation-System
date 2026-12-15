package lk.ijse.drras.service.inventory.impl;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.user.ActingUser;


import lk.ijse.drras.dto.inventory.ReservationRequestDTO;
import lk.ijse.drras.dto.inventory.ResourceMovementDTO;
import lk.ijse.drras.dto.inventory.ResourceReservationDTO;
import lk.ijse.drras.dto.inventory.StockReconciliationDTO;
import lk.ijse.drras.dto.inventory.StockTransferDTO;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.inventory.ResourceMovement;
import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.inventory.MovementType;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.inventory.ResourceMovementRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.util.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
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
    private final ActingUser actingUser;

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

        inventory.setQuantityReserved(plusQuantity(reserved(inventory), quantity));
        inventoryRepository.save(inventory);

        ResourceReservation reservation = new ResourceReservation();
        reservation.setInventory(inventory);
        reservation.setVictimRequest(victimRequest);
        reservation.setQuantity(quantity);
        reservation.setStatus(ReservationStatus.ACTIVE);
        ResourceReservation saved = resourceReservationRepository.save(reservation);

        record(inventory, saved, victimRequest, MovementType.RESERVE, quantity, StockReasons.RESERVE, null);
        return toReservationDto(saved, inventory);
    }

    // Consume a held reservation. This is the verified allocation; the request stays open.
    @Override
    @Transactional
    public ResourceReservationDTO allocate(UUID reservationId) {
        LockedReservation locked = lockedReservation(reservationId);
        applySettlement(locked, locked.reservation().getQuantity(), 0, 0, null);
        return toReservationDto(locked.reservation(), locked.inventory());
    }

    // Settle one reservation into delivered, returned, and written-off quantities.
    @Override
    @Transactional
    public void settleReservation(UUID reservationId, int delivered, int returned, int writtenOff) {
        settleReservation(reservationId, delivered, returned, writtenOff, null);
    }

    @Override
    @Transactional
    public void settleReservation(
            UUID reservationId,
            int delivered,
            int returned,
            int writtenOff,
            String writeOffReason
    ) {
        applySettlement(lockedReservation(reservationId), delivered, returned, writtenOff, writeOffReason);
    }

    private void applySettlement(
            LockedReservation locked,
            int delivered,
            int returned,
            int writtenOff,
            String writeOffReason
    ) {
        ResourceReservation reservation = locked.reservation();
        Inventory inventory = locked.inventory();
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new CustomException("Only an active reservation can be allocated");
        }
        if (delivered < 0 || returned < 0 || writtenOff < 0) {
            throw new CustomException("Handover quantities cannot be negative");
        }
        int planned = reservation.getQuantity();
        int accounted = plusQuantity(plusQuantity(delivered, returned), writtenOff);
        if (accounted != planned) {
            throw new CustomException("Handover quantities must account for the reserved quantity");
        }
        int leavingStock = plusQuantity(delivered, writtenOff);
        if (reserved(inventory) < planned || inventory.getQuantityAvailable() < leavingStock) {
            throw new CustomException("Insufficient stock");
        }

        if (delivered > 0) {
            inventory.setQuantityAvailable(minusQuantity(inventory.getQuantityAvailable(), delivered));
            inventory.setQuantityReserved(minusQuantity(reserved(inventory), delivered));
            record(inventory, reservation, reservation.getVictimRequest(),
                    MovementType.ALLOCATE, delivered, StockReasons.ALLOCATE, null);
        }
        if (returned > 0) {
            inventory.setQuantityReserved(minusQuantity(reserved(inventory), returned));
            record(inventory, reservation, reservation.getVictimRequest(),
                    MovementType.RELEASE, returned, StockReasons.RELEASE, null);
        }
        if (writtenOff > 0) {
            inventory.setQuantityAvailable(minusQuantity(inventory.getQuantityAvailable(), writtenOff));
            inventory.setQuantityReserved(minusQuantity(reserved(inventory), writtenOff));
            String reason = writeOffReason == null || writeOffReason.isBlank()
                    ? StockReasons.WRITE_OFF
                    : writeOffReason.trim();
            record(inventory, reservation, reservation.getVictimRequest(),
                    MovementType.WRITE_OFF, writtenOff, reason, null);
        }
        reservation.setStatus(ReservationStatus.ALLOCATED);
        inventoryRepository.save(inventory);
        resourceReservationRepository.save(reservation);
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

        inventory.setQuantityReserved(minusQuantity(reserved(inventory), quantity));
        reservation.setStatus(ReservationStatus.CANCELLED);
        inventoryRepository.save(inventory);
        resourceReservationRepository.save(reservation);

        record(inventory, reservation, reservation.getVictimRequest(),
                MovementType.RELEASE, quantity, StockReasons.RELEASE, null);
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
    @Transactional(readOnly = true)
    public PageResponse<ResourceMovementDTO> pageMovements(UUID inventoryId, Pageable pageable) {
        if (!inventoryRepository.existsById(inventoryId)) {
            throw new ResourceNotFoundException("Inventory not found");
        }
        return PageResponse.of(
                resourceMovementRepository.findByInventory_Id(inventoryId, pageable),
                this::toMovementDto
        );
    }

    @Override
    @Transactional
    public void receive(UUID inventoryId, int quantity) {
        if (quantity <= 0) {
            throw new CustomException("Receipt quantity must be positive");
        }
        Inventory inventory = lockedInventory(inventoryId);
        inventory.setQuantityAvailable(plusQuantity(inventory.getQuantityAvailable(), quantity));
        inventoryRepository.save(inventory);
        record(inventory, null, null, MovementType.RECEIPT, quantity, StockReasons.RECEIPT, null);
    }

    @Override
    @Transactional
    public StockTransferDTO transfer(
            UUID sourceInventoryId,
            UUID destinationInventoryId,
            int quantity,
            String reason
    ) {
        if (sourceInventoryId == null || destinationInventoryId == null) {
            throw new CustomException("Source and destination inventory are required");
        }
        if (sourceInventoryId.equals(destinationInventoryId)) {
            throw new CustomException("Source and destination inventory must differ");
        }
        if (quantity <= 0) {
            throw new CustomException("Transfer quantity must be positive");
        }
        String storedReason = StockLedger.requiredReason(reason);

        UUID firstId = sourceInventoryId.compareTo(destinationInventoryId) < 0
                ? sourceInventoryId
                : destinationInventoryId;
        UUID secondId = firstId.equals(sourceInventoryId) ? destinationInventoryId : sourceInventoryId;
        Inventory first = lockedInventory(firstId);
        Inventory second = lockedInventory(secondId);
        Inventory source = sourceInventoryId.equals(firstId) ? first : second;
        Inventory destination = destinationInventoryId.equals(firstId) ? first : second;

        if (!sameResource(source, destination)) {
            throw new CustomException("Stock can only be transferred between records of the same resource");
        }
        if (quantity > freeStock(source)) {
            throw new CustomException("Insufficient stock");
        }

        int nextSource = minusQuantity(source.getQuantityAvailable(), quantity);
        int nextDestination = plusQuantity(destination.getQuantityAvailable(), quantity);
        source.setQuantityAvailable(nextSource);
        destination.setQuantityAvailable(nextDestination);
        inventoryRepository.save(source);
        inventoryRepository.save(destination);

        UUID transferId = UUID.randomUUID();
        ResourceMovement outgoing = record(
                source, null, null, MovementType.TRANSFER_OUT, quantity, storedReason, transferId);
        ResourceMovement incoming = record(
                destination, null, null, MovementType.TRANSFER_IN, quantity, storedReason, transferId);

        StockTransferDTO dto = new StockTransferDTO();
        dto.setTransferId(transferId);
        dto.setSource(toMovementDto(outgoing));
        dto.setDestination(toMovementDto(incoming));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResourceMovementDTO> getTransfer(UUID transferId) {
        List<ResourceMovement> movements = resourceMovementRepository.findByTransferIdOrderByCreatedAtAscIdAsc(transferId);
        if (movements.isEmpty()) {
            throw new ResourceNotFoundException("Transfer not found");
        }
        return movements.stream().map(this::toMovementDto).toList();
    }

    @Override
    @Transactional
    public ResourceMovementDTO returnDelivered(UUID reservationId, int quantity, String reason) {
        if (quantity <= 0) {
            throw new CustomException("Return quantity must be positive");
        }
        String storedReason = StockLedger.requiredReason(reason);
        LockedReservation locked = lockedReservation(reservationId);
        ResourceReservation reservation = locked.reservation();
        Inventory inventory = locked.inventory();
        if (reservation.getStatus() != ReservationStatus.ALLOCATED) {
            throw new CustomException("Only delivered stock can be returned");
        }
        int remaining = deliveredRemainder(reservationId);
        if (quantity > remaining) {
            throw new CustomException("Return quantity exceeds delivered stock");
        }
        inventory.setQuantityAvailable(plusQuantity(inventory.getQuantityAvailable(), quantity));
        inventoryRepository.save(inventory);
        return toMovementDto(record(inventory, reservation, reservation.getVictimRequest(),
                MovementType.RETURN, quantity, storedReason, null));
    }

    @Override
    @Transactional(readOnly = true)
    public StockReconciliationDTO reconcile(UUID inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
        List<ResourceMovement> movements =
                resourceMovementRepository.findByInventory_IdOrderByCreatedAtAscIdAsc(inventoryId);
        StockReconciliationDTO report = new StockReconciliationDTO();
        report.setInventoryId(inventoryId);
        report.setOnHandQuantity(inventory.getQuantityAvailable());
        report.setReservedQuantity(reserved(inventory));
        report.setMovementCount(movements.size());

        if (movements.isEmpty()) {
            boolean consistent = inventory.getQuantityAvailable() == 0 && reserved(inventory) == 0;
            report.setConsistent(consistent);
            report.setFinding(consistent
                    ? "No stock and no ledger rows"
                    : "Inventory has stock but no ledger rows");
            return report;
        }

        int onHand = 0;
        int reserved = 0;
        for (ResourceMovement movement : movements) {
            int[] next = expectedBalances(onHand, reserved, movement);
            if (next == null
                    || next[0] != movement.getQuantityAvailableAfter()
                    || next[1] != movement.getQuantityReservedAfter()
                    || next[0] < 0
                    || next[1] < 0
                    || next[1] > next[0]) {
                report.setConsistent(false);
                report.setFinding("Ledger row does not follow the previous balance");
                return report;
            }
            onHand = next[0];
            reserved = next[1];
        }

        report.setLedgerOnHandQuantity(onHand);
        report.setLedgerReservedQuantity(reserved);
        boolean consistent = onHand == inventory.getQuantityAvailable() && reserved == reserved(inventory);
        report.setConsistent(consistent);
        report.setFinding(consistent
                ? "Inventory quantities match the ledger"
                : "Inventory quantities do not match the ledger");
        return report;
    }

    private LockedReservation lockedReservation(UUID reservationId) {
        UUID inventoryId = resourceReservationRepository.findInventoryIdById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        Inventory inventory = lockedInventory(inventoryId);
        ResourceReservation reservation = resourceReservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return new LockedReservation(inventory, reservation);
    }

    private ResourceMovement record(
            Inventory inventory,
            ResourceReservation reservation,
            VictimRequest victimRequest,
            MovementType movementType,
            int quantity,
            String reason,
            UUID transferId
    ) {
        return stockLedger.record(
                inventory,
                reservation,
                victimRequest,
                movementType,
                quantity,
                actingUser.require(),
                reason,
                transferId
        );
    }

    private int deliveredRemainder(UUID reservationId) {
        int delivered = 0;
        int returned = 0;
        for (ResourceMovement movement : resourceMovementRepository
                .findByReservation_IdOrderByCreatedAtAscIdAsc(reservationId)) {
            if (movement.getMovementType() == MovementType.ALLOCATE) {
                delivered = plusQuantity(delivered, movement.getQuantity());
            } else if (movement.getMovementType() == MovementType.RETURN) {
                returned = plusQuantity(returned, movement.getQuantity());
            }
        }
        return delivered - returned;
    }

    private static boolean sameResource(Inventory source, Inventory destination) {
        Resource sourceResource = source.getResource();
        Resource destinationResource = destination.getResource();
        return sourceResource != null
                && destinationResource != null
                && sourceResource.getId() != null
                && sourceResource.getId().equals(destinationResource.getId());
    }

    private static int[] expectedBalances(int onHand, int reserved, ResourceMovement movement) {
        int quantity = movement.getQuantity() == null ? 0 : movement.getQuantity();
        MovementType type = movement.getMovementType();
        if (type == null) {
            return null;
        }
        int nextOnHand = onHand;
        int nextReserved = reserved;
        switch (type) {
            case RECEIPT, TRANSFER_IN, RETURN -> {
                Integer updated = exactAdd(nextOnHand, quantity);
                if (updated == null) {
                    return null;
                }
                nextOnHand = updated;
            }
            case RESERVE -> {
                Integer updated = exactAdd(nextReserved, quantity);
                if (updated == null) {
                    return null;
                }
                nextReserved = updated;
            }
            case RELEASE -> {
                Integer updated = exactSubtract(nextReserved, quantity);
                if (updated == null) {
                    return null;
                }
                nextReserved = updated;
            }
            case ALLOCATE, WRITE_OFF -> {
                Integer updatedOnHand = exactSubtract(nextOnHand, quantity);
                Integer updatedReserved = exactSubtract(nextReserved, quantity);
                if (updatedOnHand == null || updatedReserved == null) {
                    return null;
                }
                nextOnHand = updatedOnHand;
                nextReserved = updatedReserved;
            }
            case TRANSFER_OUT -> {
                Integer updated = exactSubtract(nextOnHand, quantity);
                if (updated == null) {
                    return null;
                }
                nextOnHand = updated;
            }
            case ADJUST -> {
                if (movement.getQuantityAvailableAfter() == null
                        || Math.abs(movement.getQuantityAvailableAfter() - onHand) != quantity) {
                    return null;
                }
                nextOnHand = movement.getQuantityAvailableAfter();
            }
            default -> {
                return null;
            }
        }
        return new int[]{nextOnHand, nextReserved};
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
        return minusQuantity(inventory.getQuantityAvailable(), reserved(inventory));
    }

    private static int plusQuantity(int left, int right) {
        try {
            return Math.addExact(left, right);
        } catch (ArithmeticException exception) {
            throw new CustomException("Quantity is too large");
        }
    }

    private static int minusQuantity(int left, int right) {
        try {
            return Math.subtractExact(left, right);
        } catch (ArithmeticException exception) {
            throw new CustomException("Quantity is too large");
        }
    }

    private static Integer exactAdd(int left, int right) {
        try {
            return Math.addExact(left, right);
        } catch (ArithmeticException exception) {
            return null;
        }
    }

    private static Integer exactSubtract(int left, int right) {
        try {
            return Math.subtractExact(left, right);
        } catch (ArithmeticException exception) {
            return null;
        }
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
        dto.setId(movement.getId() == null ? null : movement.getId().toString());
        dto.setMovementType(movement.getMovementType());
        dto.setQuantity(movement.getQuantity());
        dto.setQuantityAvailableAfter(movement.getQuantityAvailableAfter());
        dto.setQuantityReservedAfter(movement.getQuantityReservedAfter());
        dto.setInventoryId(movement.getInventory().getId().toString());
        dto.setVictimRequestId(movement.getVictimRequest() == null ? null : movement.getVictimRequest().getId().toString());
        dto.setReservationId(movement.getReservation() == null ? null : movement.getReservation().getId().toString());
        dto.setActorId(movement.getActor() == null || movement.getActor().getId() == null
                ? null
                : movement.getActor().getId().toString());
        dto.setReason(movement.getReason());
        dto.setTransferId(movement.getTransferId() == null ? null : movement.getTransferId().toString());
        dto.setCreatedAt(movement.getCreatedAt());
        return dto;
    }

    private record LockedReservation(Inventory inventory, ResourceReservation reservation) {
    }
}
