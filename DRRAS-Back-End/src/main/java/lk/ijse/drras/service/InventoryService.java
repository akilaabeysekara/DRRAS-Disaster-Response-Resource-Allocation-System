package lk.ijse.drras.service;

import lk.ijse.drras.dto.InventoryDTO;

import java.util.List;

public interface InventoryService {

    InventoryDTO createInventory(InventoryDTO dto);

    InventoryDTO updateInventory(String id, InventoryDTO dto);

    InventoryDTO getInventoryById(String id);

    List<InventoryDTO> getAllInventory();

    void deleteInventory(String id);
}