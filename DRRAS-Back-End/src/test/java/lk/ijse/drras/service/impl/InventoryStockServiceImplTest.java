package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.ReservationRequestDTO;
import lk.ijse.drras.dto.ResourceReservationDTO;
import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.ResourceReservation;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.MovementType;
import lk.ijse.drras.enums.RequestStatus;
import lk.ijse.drras.enums.ReservationStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.InventoryRepository;
import lk.ijse.drras.repository.ResourceMovementRepository;
import lk.ijse.drras.repository.ResourceReservationRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryStockServiceImplTest {

    @Mock private InventoryRepository inventoryRepository;
    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private ResourceReservationRepository resourceReservationRepository;
    @Mock private ResourceMovementRepository resourceMovementRepository;

    private InventoryStockServiceImpl service;

    private final UUID inventoryId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID requestId = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private final UUID reservationId = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @BeforeEach
    void setUp() {
        service = new InventoryStockServiceImpl(
                inventoryRepository,
                victimRequestRepository,
                resourceReservationRepository,
                resourceMovementRepository,
                new StockLedger(resourceMovementRepository)
        );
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
        ArgumentCaptor<lk.ijse.drras.entity.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.ResourceMovement.class);
        verify(resourceMovementRepository).save(movement.capture());
        assertThat(movement.getValue().getMovementType()).isEqualTo(MovementType.RESERVE);
        assertThat(movement.getValue().getQuantity()).isEqualTo(4);
        assertThat(movement.getValue().getQuantityAvailableAfter()).isEqualTo(10);
        assertThat(movement.getValue().getQuantityReservedAfter()).isEqualTo(4);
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
        ArgumentCaptor<lk.ijse.drras.entity.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.ResourceMovement.class);
        verify(resourceMovementRepository, org.mockito.Mockito.times(3)).save(movement.capture());
        assertThat(movement.getAllValues()).extracting(lk.ijse.drras.entity.ResourceMovement::getMovementType)
                .containsExactly(MovementType.ALLOCATE, MovementType.RELEASE, MovementType.WRITE_OFF);
        assertThat(movement.getAllValues()).extracting(lk.ijse.drras.entity.ResourceMovement::getQuantity)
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
        ArgumentCaptor<lk.ijse.drras.entity.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.ResourceMovement.class);
        verify(resourceMovementRepository, org.mockito.Mockito.times(3)).save(movement.capture());
        assertThat(movement.getAllValues()).extracting(
                lk.ijse.drras.entity.ResourceMovement::getMovementType,
                lk.ijse.drras.entity.ResourceMovement::getQuantity,
                lk.ijse.drras.entity.ResourceMovement::getQuantityAvailableAfter,
                lk.ijse.drras.entity.ResourceMovement::getQuantityReservedAfter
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
        ArgumentCaptor<lk.ijse.drras.entity.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.ResourceMovement.class);
        verify(resourceMovementRepository).save(movement.capture());
        assertThat(movement.getValue().getMovementType()).isEqualTo(MovementType.RECEIPT);
        assertThat(movement.getValue().getQuantity()).isEqualTo(3);
        assertThat(movement.getValue().getQuantityAvailableAfter()).isEqualTo(13);
        assertThat(movement.getValue().getQuantityReservedAfter()).isEqualTo(4);
        assertThat(movement.getValue().getReservation()).isNull();
        assertThat(movement.getValue().getVictimRequest()).isNull();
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
