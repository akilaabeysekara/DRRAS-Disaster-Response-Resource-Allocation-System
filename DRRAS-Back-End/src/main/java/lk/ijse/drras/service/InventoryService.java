package lk.ijse.drras.service;

import lk.ijse.drras.dto.InventoryDTO;

import java.util.List;
import java.util.UUID;

public interface InventoryService {

    InventoryDTO createInventory(InventoryDTO dto);

    InventoryDTO updateInventory(UUID id, InventoryDTO dto);

    InventoryDTO getInventoryById(UUID id);

    List<InventoryDTO> getAllInventory(UUID resourceId);

    List<InventoryDTO> getLowStock(Integer threshold);

    void deleteInventory(UUID id);
}