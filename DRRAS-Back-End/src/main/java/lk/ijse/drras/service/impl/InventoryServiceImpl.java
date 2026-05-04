package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.InventoryDTO;
import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.InventoryRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.service.InventoryService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ResourceRepository resourceRepository;
    private final IdGenerator idGenerator;

    //Create inventory
    @Override
    public InventoryDTO createInventory(InventoryDTO dto) {

        Resource resource = resourceRepository.findById(dto.getResourceId())
                .orElseThrow(() -> new CustomException("Resource not found"));

        Inventory inventory = new Inventory();

        inventory.setId(idGenerator.generate("inventory", "INV"));
        inventory.setQuantityAvailable(dto.getQuantityAvailable());
        inventory.setResource(resource);

        Inventory saved = inventoryRepository.save(inventory);

        return convertToDTO(saved);
    }

    //Update inventory
    @Override
    public InventoryDTO updateInventory(String id, InventoryDTO dto) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new CustomException("Inventory not found"));

        if (dto.getQuantityAvailable() != null) {
            inventory.setQuantityAvailable(dto.getQuantityAvailable());
        }

        if (dto.getResourceId() != null &&
                !dto.getResourceId().equals(inventory.getResource().getId())) {

            Resource resource = resourceRepository.findById(dto.getResourceId())
                    .orElseThrow(() -> new CustomException("Resource not found"));

            inventory.setResource(resource);
        }

        Inventory updated = inventoryRepository.save(inventory);

        return convertToDTO(updated);
    }

    //Get by ID
    @Override
    public InventoryDTO getInventoryById(String id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new CustomException("Inventory not found"));

        return convertToDTO(inventory);
    }

    //Get all
    @Override
    public List<InventoryDTO> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete
    @Override
    public void deleteInventory(String id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new CustomException("Inventory not found"));

        inventoryRepository.delete(inventory);
    }

    //Entity >>>> DTO
    private InventoryDTO convertToDTO(Inventory inventory) {

        InventoryDTO dto = new InventoryDTO();

        dto.setId(inventory.getId());
        dto.setQuantityAvailable(inventory.getQuantityAvailable());
        dto.setResourceId(inventory.getResource().getId());

        return dto;
    }
}