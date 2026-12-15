package lk.ijse.drras.service.inventory.impl;
import lk.ijse.drras.service.inventory.impl.InventoryStockServiceImpl;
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
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.inventory.MovementType;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.inventory.ResourceMovementRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryStockServiceImplTest {

    @Mock private InventoryRepository inventoryRepository;
    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private ResourceReservationRepository resourceReservationRepository;
    @Mock private ResourceMovementRepository resourceMovementRepository;
    @Mock private ActingUser actingUser;

    private InventoryStockServiceImpl service;
    private User actor;

    private final UUID inventoryId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID requestId = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private final UUID reservationId = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @BeforeEach
    void setUp() {
        actor = new User();
        actor.setId(UUID.fromString("55555555-5555-5555-5555-555555555555"));
        service = new InventoryStockServiceImpl(
                inventoryRepository,
                victimRequestRepository,
                resourceReservationRepository,
                resourceMovementRepository,
                new StockLedger(resourceMovementRepository),
                actingUser
        );
        lenient().when(actingUser.require()).thenReturn(actor);
    }

    @Test
    void reserveHoldsFreeStockWithoutConsumingIt() {
        Inventory inventory = inventory(10, 0);
        VictimRequest request = request(RequestStatus.PENDING);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory));
        when(victimRequestRepository.findByIdForUpdate(requestId)).thenReturn(Optional.of(request));
        when(resourceReservationRepository.save(any())).thenAnswer(invocation -> {
            ResourceReservation reservation = invocation.getArgument(0);
            reservation.setId(reservationId);
            return reservation;
        });

        ResourceReservationDTO reserved = service.reserve(inventoryId, reservation(4));

        assertThat(reserved.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(reserved.getQuantity()).isEqualTo(4);
        assertThat(inventory.getQuantityAvailable()).isEqualTo(10);
        assertThat(inventory.getQuantityReserved()).isEqualTo(4);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.PENDING);
        ArgumentCaptor<lk.ijse.drras.entity.inventory.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.inventory.ResourceMovement.class);
        verify(resourceMovementRepository).save(movement.capture());
        assertThat(movement.getValue().getMovementType()).isEqualTo(MovementType.RESERVE);
        assertThat(movement.getValue().getQuantity()).isEqualTo(4);
        assertThat(movement.getValue().getQuantityAvailableAfter()).isEqualTo(10);
        assertThat(movement.getValue().getQuantityReservedAfter()).isEqualTo(4);
        assertThat(movement.getValue().getActor()).isSameAs(actor);
        assertThat(movement.getValue().getReason()).isEqualTo("Stock reserved");
        assertThat(movement.getValue().getTransferId()).isNull();
    }

    @Test
    void reserveRejectsInsufficientStockAndClosedRequests() {
        Inventory inventory = inventory(5, 2);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory));
        when(victimRequestRepository.findByIdForUpdate(requestId))
                .thenReturn(Optional.of(request(RequestStatus.PENDING)));

        assertThatThrownBy(() -> service.reserve(inventoryId, reservation(4)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Insufficient stock");
        assertThat(inventory.getQuantityReserved()).isEqualTo(2);

        when(victimRequestRepository.findByIdForUpdate(requestId))
                .thenReturn(Optional.of(request(RequestStatus.COMPLETED)));
        assertThatThrownBy(() -> service.reserve(inventoryId, reservation(1)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Resources can only be reserved for an open victim request");

        verify(resourceReservationRepository, never()).save(any());
        verify(resourceMovementRepository, never()).save(any());
    }

    @Test
    void allocateConsumesHeldStockOnceAndLeavesTheRequestOpen() {
        Inventory inventory = inventory(10, 4);
        VictimRequest request = request(RequestStatus.IN_PROGRESS);
        ResourceReservation reservation = reservation(inventory, request, ReservationStatus.ACTIVE, 4);
        stubLocked(inventory, reservation);

        ResourceReservationDTO allocated = service.allocate(reservationId);

        assertThat(allocated.getStatus()).isEqualTo(ReservationStatus.ALLOCATED);
        assertThat(inventory.getQuantityAvailable()).isEqualTo(6);
        assertThat(inventory.getQuantityReserved()).isEqualTo(0);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.IN_PROGRESS);

        assertThatThrownBy(() -> service.allocate(reservationId))
                .isInstanceOf(CustomException.class)
                .hasMessage("Only an active reservation can be allocated");
        assertThat(inventory.getQuantityAvailable()).isEqualTo(6);
    }

    @Test
    void settleSplitsAReservationIntoDeliveryReturnAndWriteOff() {
        Inventory inventory = inventory(10, 5);
        VictimRequest request = request(RequestStatus.IN_PROGRESS);
        ResourceReservation reservation = reservation(inventory, request, ReservationStatus.ACTIVE, 5);
        stubLocked(inventory, reservation);

        service.settleReservation(reservationId, 2, 1, 2);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.ALLOCATED);
        assertThat(reservation.getQuantity()).isEqualTo(5);
        assertThat(inventory.getQuantityAvailable()).isEqualTo(6);
        assertThat(inventory.getQuantityReserved()).isEqualTo(0);
        ArgumentCaptor<lk.ijse.drras.entity.inventory.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.inventory.ResourceMovement.class);
        verify(resourceMovementRepository, org.mockito.Mockito.times(3)).save(movement.capture());
        assertThat(movement.getAllValues()).extracting(lk.ijse.drras.entity.inventory.ResourceMovement::getMovementType)
                .containsExactly(MovementType.ALLOCATE, MovementType.RELEASE, MovementType.WRITE_OFF);
        assertThat(movement.getAllValues()).extracting(lk.ijse.drras.entity.inventory.ResourceMovement::getQuantity)
                .containsExactly(2, 1, 2);
    }

    @Test
    void settleRecordsDeliveryReturnAndWriteOffOnOneReservation() {
        Inventory inventory = inventory(10, 5);
        VictimRequest request = request(RequestStatus.IN_PROGRESS);
        ResourceReservation reservation = reservation(inventory, request, ReservationStatus.ACTIVE, 5);
        stubLocked(inventory, reservation);

        service.settleReservation(reservationId, 3, 1, 1);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.ALLOCATED);
        assertThat(reservation.getQuantity()).isEqualTo(5);
        assertThat(inventory.getQuantityAvailable()).isEqualTo(6);
        assertThat(inventory.getQuantityReserved()).isZero();
        ArgumentCaptor<lk.ijse.drras.entity.inventory.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.inventory.ResourceMovement.class);
        verify(resourceMovementRepository, org.mockito.Mockito.times(3)).save(movement.capture());
        assertThat(movement.getAllValues()).extracting(
                lk.ijse.drras.entity.inventory.ResourceMovement::getMovementType,
                lk.ijse.drras.entity.inventory.ResourceMovement::getQuantity,
                lk.ijse.drras.entity.inventory.ResourceMovement::getQuantityAvailableAfter,
                lk.ijse.drras.entity.inventory.ResourceMovement::getQuantityReservedAfter
        ).containsExactly(
                org.assertj.core.groups.Tuple.tuple(MovementType.ALLOCATE, 3, 7, 2),
                org.assertj.core.groups.Tuple.tuple(MovementType.RELEASE, 1, 7, 1),
                org.assertj.core.groups.Tuple.tuple(MovementType.WRITE_OFF, 1, 6, 0)
        );
    }

    @Test
    void settleRejectsQuantitiesThatDoNotMatchTheReservation() {
        Inventory inventory = inventory(10, 5);
        ResourceReservation reservation = reservation(
                inventory, request(RequestStatus.PENDING), ReservationStatus.ACTIVE, 5);
        stubLocked(inventory, reservation);

        assertThatThrownBy(() -> service.settleReservation(reservationId, 6, 0, 0))
                .isInstanceOf(CustomException.class)
                .hasMessage("Handover quantities must account for the reserved quantity");
        assertThat(inventory.getQuantityAvailable()).isEqualTo(10);
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void cancelReleasesHeldStockAndCannotUndoAnAllocation() {
        Inventory inventory = inventory(10, 4);
        VictimRequest request = request(RequestStatus.ASSIGNED);
        ResourceReservation reservation = reservation(inventory, request, ReservationStatus.ACTIVE, 4);
        stubLocked(inventory, reservation);

        ResourceReservationDTO cancelled = service.cancel(reservationId);

        assertThat(cancelled.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(inventory.getQuantityAvailable()).isEqualTo(10);
        assertThat(inventory.getQuantityReserved()).isEqualTo(0);

        assertThatThrownBy(() -> service.cancel(reservationId))
                .isInstanceOf(CustomException.class)
                .hasMessage("Only an active reservation can be cancelled");
        assertThat(inventory.getQuantityAvailable()).isEqualTo(10);
    }

    @Test
    void receiveAddsOnHandStockAndRecordsAReceipt() {
        Inventory inventory = inventory(10, 4);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory));

        service.receive(inventoryId, 3);

        assertThat(inventory.getQuantityAvailable()).isEqualTo(13);
        assertThat(inventory.getQuantityReserved()).isEqualTo(4);
        verify(inventoryRepository).save(inventory);
        ArgumentCaptor<lk.ijse.drras.entity.inventory.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.inventory.ResourceMovement.class);
        verify(resourceMovementRepository).save(movement.capture());
        assertThat(movement.getValue().getMovementType()).isEqualTo(MovementType.RECEIPT);
        assertThat(movement.getValue().getQuantity()).isEqualTo(3);
        assertThat(movement.getValue().getQuantityAvailableAfter()).isEqualTo(13);
        assertThat(movement.getValue().getQuantityReservedAfter()).isEqualTo(4);
        assertThat(movement.getValue().getReservation()).isNull();
        assertThat(movement.getValue().getVictimRequest()).isNull();
    }

    @Test
    void receiveRejectsAQuantityThatWouldOverflowOnHandStock() {
        Inventory inventory = inventory(Integer.MAX_VALUE - 1, 0);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory));

        assertThatThrownBy(() -> service.receive(inventoryId, 5))
                .isInstanceOf(CustomException.class)
                .hasMessage("Quantity is too large");

        assertThat(inventory.getQuantityAvailable()).isEqualTo(Integer.MAX_VALUE - 1);
        verify(inventoryRepository, never()).save(any());
        verify(resourceMovementRepository, never()).save(any());
    }

    @Test
    void transferRejectsAQuantityThatWouldOverflowTheDestination() {
        UUID destinationId = UUID.fromString("66666666-6666-6666-6666-666666666666");
        Resource water = resource();
        Inventory source = inventory(10, 0);
        source.setResource(water);
        Inventory destination = inventory(Integer.MAX_VALUE - 1, 0);
        destination.setId(destinationId);
        destination.setResource(water);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(source));
        when(inventoryRepository.findByIdForUpdate(destinationId)).thenReturn(Optional.of(destination));

        assertThatThrownBy(() -> service.transfer(inventoryId, destinationId, 5, "Move the overflow"))
                .isInstanceOf(CustomException.class)
                .hasMessage("Quantity is too large");

        assertThat(source.getQuantityAvailable()).isEqualTo(10);
        assertThat(source.getQuantityReserved()).isZero();
        assertThat(destination.getQuantityAvailable()).isEqualTo(Integer.MAX_VALUE - 1);
        assertThat(destination.getQuantityReserved()).isZero();
        verify(inventoryRepository, never()).save(any());
        verify(resourceMovementRepository, never()).save(any());
    }

    @Test
    void settlementRejectsQuantitiesThatWouldOverflowBeforeChangingStock() {
        Inventory inventory = inventory(10, 5);
        ResourceReservation reservation = reservation(
                inventory, request(RequestStatus.PENDING), ReservationStatus.ACTIVE, 5);
        stubLocked(inventory, reservation);

        assertThatThrownBy(() -> service.settleReservation(reservationId, Integer.MAX_VALUE, 1, 0))
                .isInstanceOf(CustomException.class)
                .hasMessage("Quantity is too large");

        assertThat(inventory.getQuantityAvailable()).isEqualTo(10);
        assertThat(inventory.getQuantityReserved()).isEqualTo(5);
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(reservation.getQuantity()).isEqualTo(5);
        verify(inventoryRepository, never()).save(any());
        verify(resourceReservationRepository, never()).save(any());
        verify(resourceMovementRepository, never()).save(any());
    }

    @Test
    void receiveRejectsNonPositiveQuantitiesAndAMissingInventoryRow() {
        assertThatThrownBy(() -> service.receive(inventoryId, 0))
                .isInstanceOf(CustomException.class)
                .hasMessage("Receipt quantity must be positive");
        assertThatThrownBy(() -> service.receive(inventoryId, -2))
                .isInstanceOf(CustomException.class)
                .hasMessage("Receipt quantity must be positive");
        verify(inventoryRepository, never()).findByIdForUpdate(any());

        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.receive(inventoryId, 1))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Inventory not found")
                .extracting(thrown -> ((ResourceNotFoundException) thrown).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND);
        verify(resourceMovementRepository, never()).save(any());
    }

    @Test
    void missingReservationAndInventoryAreNotFound() {
        when(resourceReservationRepository.findInventoryIdById(reservationId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.allocate(reservationId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Reservation not found")
                .extracting(thrown -> ((ResourceNotFoundException) thrown).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND);

        when(resourceReservationRepository.findById(reservationId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getReservation(reservationId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Reservation not found");

        when(inventoryRepository.existsById(inventoryId)).thenReturn(false);
        assertThatThrownBy(() -> service.getMovements(inventoryId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Inventory not found");
    }

    @Test
    void transferLinksBothSidesAtomicallyAndRejectsADifferentResource() {
        UUID destinationId = UUID.fromString("66666666-6666-6666-6666-666666666666");
        Resource water = resource();
        Inventory source = inventory(10, 4);
        source.setResource(water);
        Inventory destination = inventory(1, 0);
        destination.setId(destinationId);
        destination.setResource(water);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(source));
        when(inventoryRepository.findByIdForUpdate(destinationId)).thenReturn(Optional.of(destination));

        StockTransferDTO transferred = service.transfer(inventoryId, destinationId, 3, "Move to the clinic");

        assertThat(transferred.getTransferId()).isNotNull();
        assertThat(transferred.getSource().getMovementType()).isEqualTo(MovementType.TRANSFER_OUT);
        assertThat(transferred.getDestination().getMovementType()).isEqualTo(MovementType.TRANSFER_IN);
        assertThat(transferred.getSource().getTransferId()).isEqualTo(transferred.getTransferId().toString());
        assertThat(transferred.getDestination().getTransferId()).isEqualTo(transferred.getTransferId().toString());
        assertThat(transferred.getSource().getActorId()).isEqualTo(actor.getId().toString());
        assertThat(transferred.getSource().getReason()).isEqualTo("Move to the clinic");
        assertThat(source.getQuantityAvailable()).isEqualTo(7);
        assertThat(source.getQuantityReserved()).isEqualTo(4);
        assertThat(destination.getQuantityAvailable()).isEqualTo(4);
        assertThat(destination.getQuantityReserved()).isZero();

        ArgumentCaptor<ResourceMovement> movements = ArgumentCaptor.forClass(ResourceMovement.class);
        verify(resourceMovementRepository, times(2)).save(movements.capture());
        assertThat(movements.getAllValues()).extracting(ResourceMovement::getTransferId)
                .containsOnly(transferred.getTransferId());

        Resource other = resource();
        other.setId(UUID.fromString("77777777-7777-7777-7777-777777777777"));
        destination.setResource(other);
        assertThatThrownBy(() -> service.transfer(inventoryId, destinationId, 1, "Wrong resource"))
                .isInstanceOf(CustomException.class)
                .hasMessage("Stock can only be transferred between records of the same resource");

        source.setQuantityAvailable(10);
        source.setQuantityReserved(8);
        destination.setResource(water);
        assertThatThrownBy(() -> service.transfer(inventoryId, destinationId, 3, "Too much"))
                .isInstanceOf(CustomException.class)
                .hasMessage("Insufficient stock");
        assertThatThrownBy(() -> service.transfer(inventoryId, inventoryId, 1, "Same row"))
                .isInstanceOf(CustomException.class)
                .hasMessage("Source and destination inventory must differ");
    }

    @Test
    void returnRestoresOnlyDeliveredStockThatHasNotAlreadyComeBack() {
        Inventory inventory = inventory(0, 0);
        ResourceReservation reservation = reservation(inventory, request(RequestStatus.COMPLETED), ReservationStatus.ALLOCATED, 5);
        stubLocked(inventory, reservation);
        ResourceMovement allocated = movement(MovementType.ALLOCATE, 5);
        when(resourceMovementRepository.findByReservation_IdOrderByCreatedAtAscIdAsc(reservationId))
                .thenReturn(List.of(allocated));

        ResourceMovementDTO returned = service.returnDelivered(reservationId, 2, "Unopened packs");

        assertThat(returned.getMovementType()).isEqualTo(MovementType.RETURN);
        assertThat(returned.getQuantity()).isEqualTo(2);
        assertThat(returned.getActorId()).isEqualTo(actor.getId().toString());
        assertThat(returned.getReason()).isEqualTo("Unopened packs");
        assertThat(inventory.getQuantityAvailable()).isEqualTo(2);
        assertThat(inventory.getQuantityReserved()).isZero();
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.ALLOCATED);

        ResourceMovement already = movement(MovementType.RETURN, 2);
        when(resourceMovementRepository.findByReservation_IdOrderByCreatedAtAscIdAsc(reservationId))
                .thenReturn(List.of(allocated, already));
        assertThatThrownBy(() -> service.returnDelivered(reservationId, 4, "Too many"))
                .isInstanceOf(CustomException.class)
                .hasMessage("Return quantity exceeds delivered stock");

        reservation.setStatus(ReservationStatus.ACTIVE);
        assertThatThrownBy(() -> service.returnDelivered(reservationId, 1, "Still held"))
                .isInstanceOf(CustomException.class)
                .hasMessage("Only delivered stock can be returned");
    }

    @Test
    void reconciliationReportsALedgerMismatchWithoutChangingStock() {
        Inventory inventory = inventory(10, 0);
        when(inventoryRepository.findById(inventoryId)).thenReturn(Optional.of(inventory));
        ResourceMovement receipt = movement(MovementType.RECEIPT, 10);
        receipt.setQuantityAvailableAfter(10);
        receipt.setQuantityReservedAfter(0);
        when(resourceMovementRepository.findByInventory_IdOrderByCreatedAtAscIdAsc(inventoryId))
                .thenReturn(List.of(receipt));

        StockReconciliationDTO matched = service.reconcile(inventoryId);

        assertThat(matched.isConsistent()).isTrue();
        assertThat(matched.getLedgerOnHandQuantity()).isEqualTo(10);
        assertThat(matched.getFinding()).isEqualTo("Inventory quantities match the ledger");
        assertThat(inventory.getQuantityAvailable()).isEqualTo(10);

        inventory.setQuantityAvailable(7);
        StockReconciliationDTO drifted = service.reconcile(inventoryId);
        assertThat(drifted.isConsistent()).isFalse();
        assertThat(drifted.getFinding()).isEqualTo("Inventory quantities do not match the ledger");
        assertThat(inventory.getQuantityAvailable()).isEqualTo(7);
        verify(inventoryRepository, never()).save(any());
    }

    private void stubLocked(Inventory inventory, ResourceReservation reservation) {
        when(resourceReservationRepository.findInventoryIdById(reservationId)).thenReturn(Optional.of(inventoryId));
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory));
        when(resourceReservationRepository.findByIdForUpdate(reservationId)).thenReturn(Optional.of(reservation));
    }

    private ReservationRequestDTO reservation(int quantity) {
        ReservationRequestDTO dto = new ReservationRequestDTO();
        dto.setVictimRequestId(requestId.toString());
        dto.setQuantity(quantity);
        return dto;
    }

    private Inventory inventory(int available, int reserved) {
        Inventory inventory = new Inventory();
        inventory.setId(inventoryId);
        inventory.setQuantityAvailable(available);
        inventory.setQuantityReserved(reserved);
        return inventory;
    }

    private Resource resource() {
        Resource resource = new Resource();
        resource.setId(UUID.fromString("44444444-4444-4444-4444-444444444444"));
        return resource;
    }

    private ResourceMovement movement(MovementType type, int quantity) {
        ResourceMovement movement = new ResourceMovement();
        movement.setMovementType(type);
        movement.setQuantity(quantity);
        movement.setInventory(inventory(0, 0));
        return movement;
    }

    private VictimRequest request(RequestStatus status) {
        VictimRequest request = new VictimRequest();
        request.setId(requestId);
        request.setStatus(status);
        return request;
    }

    private ResourceReservation reservation(
            Inventory inventory,
            VictimRequest request,
            ReservationStatus status,
            int quantity
    ) {
        ResourceReservation reservation = new ResourceReservation();
        reservation.setId(reservationId);
        reservation.setInventory(inventory);
        reservation.setVictimRequest(request);
        reservation.setStatus(status);
        reservation.setQuantity(quantity);
        return reservation;
    }
}
