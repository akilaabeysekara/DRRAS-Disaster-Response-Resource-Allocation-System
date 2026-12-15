package lk.ijse.drras.service.inventory.impl;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.user.ActingUser;


import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.enums.inventory.MovementType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.inventory.ResourceMovementRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.util.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ResourceRepository resourceRepository;
    private final ResourceReservationRepository resourceReservationRepository;
    private final ResourceMovementRepository resourceMovementRepository;
    private final StockLedger stockLedger;
    private final GeoLocationRepository geoLocationRepository;
    private final ActingUser actingUser;

    //Create inventory
    @Override
    @Transactional
    public InventoryDTO createInventory(InventoryDTO dto) {

        int quantity = requireOnHandQuantity(dto.getQuantityAvailable());
        Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        Inventory inventory = new Inventory();
        inventory.setQuantityAvailable(quantity);
        inventory.setQuantityReserved(0);
        inventory.setResource(resource);
        if (dto.getLocationId() != null && !dto.getLocationId().isBlank()) {
            inventory.setLocation(located(dto.getLocationId()));
        }

        Inventory saved = inventoryRepository.save(inventory);
        if (quantity > 0) {
            record(saved, MovementType.RECEIPT, quantity, StockReasons.RECEIPT);
        }

        return convertToDTO(saved);
    }

    //Update inventory
    @Override
    @Transactional
    public InventoryDTO updateInventory(UUID id, InventoryDTO dto) {

        Inventory inventory = inventoryRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

        if (dto.getQuantityAvailable() != null) {
            int quantity = requireOnHandQuantity(dto.getQuantityAvailable());
            int reserved = reserved(inventory);
            if (quantity < reserved) {
                throw new CustomException("On-hand quantity cannot fall below reserved stock");
            }
            int previous = inventory.getQuantityAvailable();
            if (quantity != previous) {
                String reason = adjustmentReason(dto.getAdjustmentReason());
                inventory.setQuantityAvailable(quantity);
                record(inventory, MovementType.ADJUST, Math.abs(quantity - previous), reason);
            }
        }

        if (dto.getResourceId() != null &&
                !dto.getResourceId().equals(inventory.getResource().getId().toString())) {

            if (reserved(inventory) > 0) {
                throw new CustomException("Reserved stock must be released before the resource is changed");
            }

            Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

            inventory.setResource(resource);
        }

        if (dto.getLocationId() != null && !dto.getLocationId().isBlank()) {
            inventory.setLocation(located(dto.getLocationId()));
        }

        Inventory updated = inventoryRepository.save(inventory);

        return convertToDTO(updated);
    }

    //Get by ID
    @Override
    public InventoryDTO getInventoryById(UUID id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

        return convertToDTO(inventory);
    }

    //Get all, optionally limited to one resource
    @Override
    public List<InventoryDTO> getAllInventory(UUID resourceId) {

        List<Inventory> rows = resourceId == null
                ? inventoryRepository.findAll()
                : inventoryRepository.findByResource_IdOrderByIdAsc(resourceId);

        return rows.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InventoryDTO> pageInventory(UUID resourceId, Pageable pageable) {
        return PageResponse.of(resourceId == null
                ? inventoryRepository.findAll(pageable)
                : inventoryRepository.findByResource_Id(resourceId, pageable), this::convertToDTO);
    }

    @Override
    public List<InventoryDTO> getLowStock(Integer threshold) {
        int limit = requireThreshold(threshold);
        return inventoryRepository.findWithFreeStockAtMost(limit)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InventoryDTO> pageLowStock(Integer threshold, Pageable pageable) {
        int limit = requireThreshold(threshold);
        return PageResponse.of(inventoryRepository.pageWithFreeStockAtMost(limit, pageable), this::convertToDTO);
    }

    @Override
    @Transactional
    public InventoryDTO adjust(UUID id, int quantityOnHand, String reason) {
        InventoryDTO dto = new InventoryDTO();
        dto.setQuantityAvailable(quantityOnHand);
        dto.setAdjustmentReason(reason);
        return updateInventory(id, dto);
    }

    //Delete
    @Override
    @Transactional
    public void deleteInventory(UUID id) {

        Inventory inventory = inventoryRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

        if (reserved(inventory) > 0) {
            throw new CustomException("Reserved stock must be released before the inventory record is deleted");
        }
        if (resourceReservationRepository.existsByInventory_Id(id)
                || resourceMovementRepository.existsByInventory_Id(id)) {
            throw new CustomException("Inventory with recorded stock movements cannot be deleted");
        }

        inventoryRepository.delete(inventory);
    }

    //Entity >>>> DTO
    private InventoryDTO convertToDTO(Inventory inventory) {

        InventoryDTO dto = new InventoryDTO();

        dto.setId(inventory.getId().toString());
        int reserved = reserved(inventory);
        dto.setQuantityAvailable(inventory.getQuantityAvailable());
        dto.setQuantityReserved(reserved);
        dto.setQuantityFree(inventory.getQuantityAvailable() - reserved);
        dto.setResourceId(inventory.getResource().getId().toString());
        if (inventory.getLocation() != null) {
            dto.setLocationId(inventory.getLocation().getId().toString());
        }

        return dto;
    }

    private GeoLocation located(String locationId) {
        UUID id;
        try {
            id = UUID.fromString(locationId);
        } catch (IllegalArgumentException exception) {
            throw new CustomException("Location is required");
        }
        return geoLocationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
    }

    private static int requireOnHandQuantity(Integer quantity) {
        if (quantity == null) {
            throw new CustomException("Quantity is required");
        }
        if (quantity < 0) {
            throw new CustomException("Quantity cannot be negative");
        }
        return quantity;
    }

    private static int reserved(Inventory inventory) {
        return inventory.getQuantityReserved() == null ? 0 : inventory.getQuantityReserved();
    }

    private static int requireThreshold(Integer threshold) {
        if (threshold == null) {
            throw new CustomException("Low-stock threshold is required");
        }
        if (threshold < 0) {
            throw new CustomException("Low-stock threshold cannot be negative");
        }
        return threshold;
    }

    private static String adjustmentReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CustomException("An adjustment reason is required");
        }
        return StockLedger.requiredReason(reason);
    }

    private void record(Inventory inventory, MovementType movementType, int quantity, String reason) {
        stockLedger.record(inventory, null, null, movementType, quantity, actingUser.require(), reason, null);
    }
}