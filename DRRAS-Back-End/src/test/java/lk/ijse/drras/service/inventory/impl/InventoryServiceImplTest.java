package lk.ijse.drras.service.inventory.impl;
import lk.ijse.drras.service.inventory.impl.InventoryServiceImpl;
import lk.ijse.drras.service.user.ActingUser;


import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.inventory.MovementType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.inventory.ResourceMovementRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock private InventoryRepository inventoryRepository;
    @Mock private ResourceRepository resourceRepository;
    @Mock private ResourceReservationRepository resourceReservationRepository;
    @Mock private ResourceMovementRepository resourceMovementRepository;
    @Mock private ActingUser actingUser;

    private InventoryServiceImpl service;
    private User actor;

    private final UUID inventoryId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID resourceId = UUID.fromString("44444444-4444-4444-4444-444444444444");

    @BeforeEach
    void setUp() {
        actor = new User();
        actor.setId(UUID.fromString("55555555-5555-5555-5555-555555555555"));
        service = new InventoryServiceImpl(
                inventoryRepository,
                resourceRepository,
                resourceReservationRepository,
                resourceMovementRepository,
                new StockLedger(resourceMovementRepository),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.geo.GeoLocationRepository.class),
                actingUser
        );
        lenient().when(actingUser.require()).thenReturn(actor);
    }

    @Test
    void createRejectsANegativeQuantity() {
        InventoryDTO dto = new InventoryDTO();
        dto.setQuantityAvailable(-1);
        dto.setResourceId(resourceId.toString());

        assertThatThrownBy(() -> service.createInventory(dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("Quantity cannot be negative");

        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void updateCannotDropOnHandStockBelowTheReservedQuantity() {
        Inventory inventory = inventory(10, 4);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory));

        InventoryDTO dto = new InventoryDTO();
        dto.setQuantityAvailable(3);
        dto.setResourceId(resourceId.toString());

        assertThatThrownBy(() -> service.updateInventory(inventoryId, dto))
                .isInstanceOf(CustomException.class)
                .hasMessage("On-hand quantity cannot fall below reserved stock");

        assertThat(inventory.getQuantityAvailable()).isEqualTo(10);
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void deleteRejectsARecordThatStillHasReservedStock() {
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory(10, 4)));

        assertThatThrownBy(() -> service.deleteInventory(inventoryId))
                .isInstanceOf(CustomException.class)
                .hasMessage("Reserved stock must be released before the inventory record is deleted");

        verify(inventoryRepository, never()).delete(any());
    }

    @Test
    void updateRecordsAnAdjustmentAndReportsFreeStock() {
        Inventory inventory = inventory(10, 4);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(inventory)).thenReturn(inventory);

        InventoryDTO dto = new InventoryDTO();
        dto.setQuantityAvailable(8);
        dto.setResourceId(resourceId.toString());
        dto.setAdjustmentReason("Cycle count");

        InventoryDTO updated = service.updateInventory(inventoryId, dto);

        assertThat(updated.getQuantityAvailable()).isEqualTo(8);
        assertThat(updated.getQuantityReserved()).isEqualTo(4);
        assertThat(updated.getQuantityFree()).isEqualTo(4);
        ArgumentCaptor<lk.ijse.drras.entity.inventory.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.inventory.ResourceMovement.class);
        verify(resourceMovementRepository).save(movement.capture());
        assertThat(movement.getValue().getMovementType()).isEqualTo(MovementType.ADJUST);
        assertThat(movement.getValue().getQuantity()).isEqualTo(2);
        assertThat(movement.getValue().getQuantityAvailableAfter()).isEqualTo(8);
        assertThat(movement.getValue().getQuantityReservedAfter()).isEqualTo(4);
        assertThat(movement.getValue().getActor()).isSameAs(actor);
        assertThat(movement.getValue().getReason()).isEqualTo("Cycle count");
        assertThat(updated.getQuantityAvailable()).isEqualTo(8);
    }

    @Test
    void adjustmentRequiresAReasonAndAnIncreaseUsesTheAbsoluteQuantity() {
        Inventory inventory = inventory(10, 4);
        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.of(inventory));

        InventoryDTO missing = new InventoryDTO();
        missing.setQuantityAvailable(8);
        missing.setResourceId(resourceId.toString());
        assertThatThrownBy(() -> service.updateInventory(inventoryId, missing))
                .isInstanceOf(CustomException.class)
                .hasMessage("An adjustment reason is required");
        assertThat(inventory.getQuantityAvailable()).isEqualTo(10);
        verify(resourceMovementRepository, never()).save(any());

        when(inventoryRepository.save(inventory)).thenReturn(inventory);
        service.adjust(inventoryId, 12, "Delivery counted late");

        ArgumentCaptor<lk.ijse.drras.entity.inventory.ResourceMovement> movement =
                ArgumentCaptor.forClass(lk.ijse.drras.entity.inventory.ResourceMovement.class);
        verify(resourceMovementRepository).save(movement.capture());
        assertThat(movement.getValue().getMovementType()).isEqualTo(MovementType.ADJUST);
        assertThat(movement.getValue().getQuantity()).isEqualTo(2);
        assertThat(movement.getValue().getQuantityAvailableAfter()).isEqualTo(12);
        assertThat(movement.getValue().getActor().getId()).isEqualTo(actor.getId());
    }

    @Test
    void freeStockIsOnHandMinusReservedAndLowStockUsesThatQuantity() {
        Inventory held = inventory(10, 4);
        when(inventoryRepository.findById(inventoryId)).thenReturn(Optional.of(held));

        InventoryDTO fetched = service.getInventoryById(inventoryId);

        assertThat(fetched.getQuantityFree()).isEqualTo(6);
        when(inventoryRepository.findByResource_IdOrderByIdAsc(resourceId)).thenReturn(List.of(held));
        assertThat(service.getAllInventory(resourceId))
                .extracting(InventoryDTO::getQuantityFree)
                .containsExactly(6);

        when(inventoryRepository.findWithFreeStockAtMost(6)).thenReturn(List.of(held));
        assertThat(service.getLowStock(6))
                .extracting(InventoryDTO::getId)
                .containsExactly(inventoryId.toString());

        assertThatThrownBy(() -> service.getLowStock(-1))
                .isInstanceOf(CustomException.class)
                .hasMessage("Low-stock threshold cannot be negative");
        assertThatThrownBy(() -> service.getLowStock(null))
                .isInstanceOf(CustomException.class)
                .hasMessage("Low-stock threshold is required");
        verify(inventoryRepository, never()).findWithFreeStockAtMost(-1);
    }

    @Test
    void missingInventoryAndResourceAreNotFound() {
        when(inventoryRepository.findById(inventoryId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getInventoryById(inventoryId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Inventory not found")
                .extracting(thrown -> ((ResourceNotFoundException) thrown).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND);

        when(inventoryRepository.findByIdForUpdate(inventoryId)).thenReturn(Optional.empty());
        InventoryDTO update = new InventoryDTO();
        update.setQuantityAvailable(1);
        update.setResourceId(resourceId.toString());
        assertThatThrownBy(() -> service.updateInventory(inventoryId, update))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Inventory not found");

        when(resourceRepository.findById(resourceId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createInventory(update))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Resource not found");
        verify(inventoryRepository, never()).save(any());
    }

    private Inventory inventory(int available, int reserved) {
        Resource resource = new Resource();
        resource.setId(resourceId);
        Inventory inventory = new Inventory();
        inventory.setId(inventoryId);
        inventory.setQuantityAvailable(available);
        inventory.setQuantityReserved(reserved);
        inventory.setResource(resource);
        return inventory;
    }
}
