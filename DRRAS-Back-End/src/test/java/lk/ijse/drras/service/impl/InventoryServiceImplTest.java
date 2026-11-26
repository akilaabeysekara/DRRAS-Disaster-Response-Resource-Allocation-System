package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.InventoryDTO;
import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.InventoryRepository;
import lk.ijse.drras.repository.ResourceMovementRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.ResourceReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock private InventoryRepository inventoryRepository;
    @Mock private ResourceRepository resourceRepository;
    @Mock private ResourceReservationRepository resourceReservationRepository;
    @Mock private ResourceMovementRepository resourceMovementRepository;

    private InventoryServiceImpl service;

    private final UUID inventoryId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID resourceId = UUID.fromString("44444444-4444-4444-4444-444444444444");

    @BeforeEach
    void setUp() {
        service = new InventoryServiceImpl(
                inventoryRepository,
                resourceRepository,
                resourceReservationRepository,
                resourceMovementRepository,
                new StockLedger(resourceMovementRepository)
        );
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
