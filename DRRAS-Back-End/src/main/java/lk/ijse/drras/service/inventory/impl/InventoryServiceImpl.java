package lk.ijse.drras.service.inventory.impl;

import lk.ijse.drras.dto.inventory.inventory.*;
import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.resource.Resource;
import lk.ijse.drras.mapper.inventory.InventoryMapper;
import lk.ijse.drras.repository.aid.ReliefCenterRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.resource.ResourceRepository;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ReliefCenterRepository reliefCenterRepository;
    private final ResourceRepository resourceRepository;
    private final InventoryMapper mapper;
    private final IdGenerator idGenerator;

    //Create inventory
    @Override
    public InventoryResponseDTO createInventory(InventoryCreateDTO dto) {

        //Check relief center exists
        ReliefCenter reliefCenter = reliefCenterRepository.findById(dto.getReliefCenterId())
                .orElseThrow(() -> new RuntimeException("Relief center not found"));

        //Check resource exists
        Resource resource = resourceRepository.findById(dto.getResourceId())
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        //Check duplicate inventory
        inventoryRepository
                .findByReliefCenter_IdAndResource_Id(dto.getReliefCenterId(), dto.getResourceId())
                .ifPresent(i -> {
                    throw new RuntimeException("Inventory already exists for this resource and relief center");
                });

        //Convert DTO to entity
        Inventory inventory = mapper.toEntity(dto);

        //Generate ID
        inventory.setId(idGenerator.generate("inventory", "INV"));

        //Set managed entities
        inventory.setReliefCenter(reliefCenter);
        inventory.setResource(resource);

        //Save inventory
        Inventory saved = inventoryRepository.save(inventory);

        return mapper.toResponseDTO(saved);
    }


    //Update inventory
    @Override
    public InventoryResponseDTO updateInventory(InventoryUpdateDTO dto) {

        //Find inventory
        Inventory inventory = inventoryRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        //Update entity values
        mapper.updateEntity(dto, inventory);

        Inventory updated = inventoryRepository.save(inventory);

        return mapper.toResponseDTO(updated);
    }


    //Check low stock inventories
    @Override
    public List<InventoryResponseDTO> checkLowStockAlert() {

        //Find inventories where stock is below threshold
        List<Inventory> lowStock = inventoryRepository.findLowStockItems();

        return mapper.toResponseDTOList(lowStock);
    }


    //Get inventory by id
    @Override
    public InventoryResponseDTO getInventoryById(String id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        return mapper.toResponseDTO(inventory);
    }


    //Get all inventory
    @Override
    public List<InventoryResponseDTO> getAllInventory() {

        return mapper.toResponseDTOList(
                inventoryRepository.findAll()
        );
    }


    //Delete inventory
    @Override
    public void deleteInventory(String id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        inventoryRepository.delete(inventory);
    }
}