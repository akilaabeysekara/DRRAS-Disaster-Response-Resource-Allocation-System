package lk.ijse.drras.service.inventory;

import lk.ijse.drras.dto.inventory.inventory.*;

import java.util.List;

public interface InventoryService {

    //Create inventory record
    InventoryResponseDTO createInventory(InventoryCreateDTO dto);

    //Update inventory record
    InventoryResponseDTO updateInventory(InventoryUpdateDTO dto);

    //Get inventories with low stock
    List<InventoryResponseDTO> checkLowStockAlert();

    //Get inventory by id
    InventoryResponseDTO getInventoryById(String id);

    //Get all inventory
    List<InventoryResponseDTO> getAllInventory();

    //Delete inventory
    void deleteInventory(String id);
}